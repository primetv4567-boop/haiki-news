@file:UnstableApi
package com.tv.haiti.ui

import android.animation.AnimatorSet
import android.animation.LayoutTransition
import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.RelativeLayout
import androidx.activity.addCallback
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat.startActivity
import androidx.fragment.app.FragmentActivity
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.upstream.DefaultAllocator
import com.tv.haiti.R
import com.tv.haiti.databinding.ActivityMainTestBinding
import com.tv.haiti.utils.BindingAdapters
import com.tv.haiti.utils.Utils.jsonData
import com.tv.haiti.utils.ensureHttps
import com.tv.haiti.utils.toast
import com.tv.network.models.Item
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    /***/
    private var _binding: ActivityMainTestBinding? = null
    private val binding get() = _binding!!

    /***/
    private var categoryListFragment: MainDataFragment? = null

    /***/
    private var categoryFocusedItemPosition = 0
    /***/
    private var currentSelectedItem: Item? = null
    /***/
    private var clickedCategoryItem: Item? = null
    /***/
    private var exoPlayer: ExoPlayer? = null
    /***/
    private var mediaItemsList: MutableList<MediaItem> = mutableListOf()
    /***/
    var fullscreen: Boolean = false

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clockRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainTestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpClock()
        onBackPressedDispatcher.addCallback(this) {
            if (fullscreen){
                toggleFullScreen()
            }else{
                finishAffinity()
            }
        }
        showCategoryListFragment()
        initializePlayer()
        Handler(Looper.getMainLooper()).postDelayed({
            categoryListFragment?.listItems = jsonData
        }, 100)


        binding.layoutTitleHeader.post {
            val headerLocation = IntArray(2)
            val parentLocation = IntArray(2)

            // Get absolute positions
            binding.layoutTitleHeader.getLocationOnScreen(headerLocation)
            binding.relativeLayoutOutermost.getLocationOnScreen(parentLocation)

            // Calculate topMargin from layoutTitleHeader's bottom
            val headerBottomY = headerLocation[1] + binding.layoutTitleHeader.height
            val topMargin = headerBottomY - parentLocation[1]

            // Calculate start margin from layoutTitleHeader's left
            val startMargin = headerLocation[0] - parentLocation[0]

            // Update frame_layout_main
            val params = binding.frameLayoutMain.layoutParams as RelativeLayout.LayoutParams

            val originalWidth = resources.getDimension(R.dimen.right_view_width)
            val dpToSubtract = 30 * resources.displayMetrics.density
            val viewWidth = (originalWidth - dpToSubtract).toInt()
            val viewHeight = (viewWidth * 9f / 16f).toInt()

            params.width = viewWidth
            params.height = viewHeight

            // Set calculated margins
            params.setMargins(startMargin, topMargin, 0, 0)

            // Remove previous alignment rules if any
            params.removeRule(RelativeLayout.ALIGN_PARENT_END)
            params.removeRule(RelativeLayout.BELOW)

            binding.frameLayoutMain.layoutParams = params
        }

    }


    private fun setUpClock() {
        clockRunnable = object : Runnable {
            override fun run() {
                val currentTime = Calendar.getInstance().time
                val formatter = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
                binding.textClock.text = formatter.format(currentTime)
                handler.postDelayed(this, 1000)
            }
        }

        handler.post(clockRunnable)
    }

    private fun showCategoryListFragment() {
        categoryListFragment = MainDataFragment(
            onItemSelect = { selectedItem, selectedIndex, _ ->
                if (!fullscreen){
                    Timber.e("category selectedIndex: ${selectedItem.title}")
                    categoryFocusedItemPosition = selectedIndex
                    currentSelectedItem = selectedItem
                    showVideoView()
                    /*if (!selectedItem.paid || Utils.hasActiveSubscription) {
                        binding.pressNote.setText(resources.getString(R.string.press_ok_for_full_screen))
                    }else{
                        binding.pressNote.setText(resources.getString(R.string.press_ok_for_subscribe))
                    }*/
                    binding.pressNote.setText(resources.getString(R.string.press_ok_for_full_screen))
                }

            },
            onItemClick = { selectedItem, selectedIndex, _ ->
                Timber.e("category onItemClick: ${selectedItem.title}")
                clickedCategoryItem = selectedItem
                /*if (!selectedItem.paid || Utils.hasActiveSubscription) {
                    toggleFullScreen()
                }else{
                    showPurchaseDialog()
                }*/
                toggleFullScreen()
            }
        )
        categoryListFragment?.let { dataFragment ->
            val fragmentTransaction = supportFragmentManager.beginTransaction()
            fragmentTransaction
                .replace(binding.containerCategory.id, dataFragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun showVideoView() {
        currentSelectedItem?.let {
            BindingAdapters.setImageUrl(binding.ivVideoFrameHeaderImage, it.image)
            binding.ivVideoFrameHeaderText.text = it.title
            createMediaItem()
            playVideo()
        }
    }

    /**
     * Player */

    private fun initializePlayer() {
        releasePlayer()

        val loadControl: LoadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(50_000, 50_000, 2500, 5000)
            .setTargetBufferBytes(DefaultLoadControl.DEFAULT_TARGET_BUFFER_BYTES)
            .setAllocator(DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE))
            .setPrioritizeTimeOverSizeThresholds(DefaultLoadControl.DEFAULT_PRIORITIZE_TIME_OVER_SIZE_THRESHOLDS)
            .build()

        exoPlayer = ExoPlayer.Builder(this)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setHandleAudioBecomingNoisy(true)
            .setRenderersFactory(
                DefaultRenderersFactory(this)
                    .setEnableDecoderFallback(true)
                    .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
            )
            .setLoadControl(loadControl)
            .setSeekBackIncrementMs(10000)
            .setSeekForwardIncrementMs(10000)
            .setMediaSourceFactory(createMediaSourceFactory())
            .build()
        binding.playerView.player = exoPlayer
        playerListener()
        binding.playerView.hideController()
    }

    private fun createMediaSourceFactory(): MediaSource.Factory {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(30_000)   // Increase from default 8s
            .setReadTimeoutMs(30_000)      // Increase from default 8s
            .setAllowCrossProtocolRedirects(true)

        val dataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)
        val defaultMediaSourceFactory = DefaultMediaSourceFactory(this)
            .setDataSourceFactory(dataSourceFactory)

        return defaultMediaSourceFactory
    }

    private fun createMediaItem () {
        val videoUrl = currentSelectedItem?.streamURL
        val finalVideoUrl = videoUrl.ensureHttps()
        Timber.e("finalVideoUrl: $finalVideoUrl")
        val mediaItem = MediaItem.Builder()
            .setMediaId(finalVideoUrl)
            .setUri(finalVideoUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(currentSelectedItem?.title)
                    .build()
            ).build()
        mediaItemsList.clear()
        mediaItemsList.add(mediaItem)
    }

    private fun playVideo(){
        exoPlayer?.apply {
            setMediaItems(mediaItemsList)
            prepare()
            play()
            binding.playerView.hideController()
        }
    }

    private fun playerListener() {
        exoPlayer?.addListener(object : Player.Listener {

            override fun onPlayerError(error: PlaybackException) {
                super.onPlayerError(error)
                Timber.e("playerOnError: onPlayerError: ${error.message}")
                playVideo()
            }
        })
    }

    private fun releasePlayer() {
        exoPlayer?.let { player ->
            player.playWhenReady = player.playWhenReady
            player.release()
            exoPlayer = null
        }
    }

    /*private fun toggleFullscreenPlayerView(
        constraintLayout: ConstraintLayout,
        isFullscreen: Boolean
    ): Boolean {
        val initialConstraintSet = ConstraintSet().apply { clone(constraintLayout) }
        val fullscreenConstraintSet = ConstraintSet().apply {
            clone(constraintLayout)
            connect(binding.playerView.id, ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP)
            connect(binding.playerView.id, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
            connect(binding.playerView.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            connect(binding.playerView.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
            constrainWidth(binding.playerView.id, ConstraintSet.MATCH_CONSTRAINT)
            constrainHeight(binding.playerView.id, ConstraintSet.MATCH_CONSTRAINT)
        }

        if (isFullscreen) {
            initialConstraintSet.applyTo(constraintLayout)
            binding.playerView.animate().scaleX(1f).scaleY(1f).setDuration(300).start()
        } else {
            fullscreenConstraintSet.applyTo(constraintLayout)
            binding.playerView.animate().scaleX(1f).scaleY(1f).setDuration(300).start()
        }
        return !isFullscreen
    }*/
    private fun animatePlayerView(
        playerView: View,
        rootLayout: View,
        scaleHeight: Double,
        scaleWidth: Double,
    ) {
        // Get initial dimensions
        val initialWidth = playerView.width
        val initialHeight = playerView.height

        // New dimensions
        val newWidth = scaleWidth.toFloat()
        val newHeight = scaleHeight.toFloat()

        // Calculate scale factors
        val scaleX = newWidth / initialWidth
        val scaleY = newHeight / initialHeight

        // Define scale animations
        val scaleUp = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(playerView, "scaleX", 1f, scaleX),
                ObjectAnimator.ofFloat(playerView, "scaleY", 1f, scaleY)
            )
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }

        val scaleDown = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(playerView, "scaleX", scaleX, 1f),
                ObjectAnimator.ofFloat(playerView, "scaleY", scaleY, 1f)
            )
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }

        // Start the scale up animation
        scaleUp.start()

        // Start the scale down animation after a delay
        scaleUp.doOnEnd {
            rootLayout.postDelayed({ scaleDown.start() }, 10000)
        }
    }

    private fun toggleFullScreen() {
        if (fullscreen) {
            (binding.frameLayoutMain as ViewGroup).layoutTransition.disableTransitionType(LayoutTransition.CHANGING)
            binding.layoutTitleHeader.post {
                val headerLocation = IntArray(2)
                val parentLocation = IntArray(2)

                // Get absolute positions
                binding.layoutTitleHeader.getLocationOnScreen(headerLocation)
                binding.relativeLayoutOutermost.getLocationOnScreen(parentLocation)

                // Calculate topMargin from layoutTitleHeader's bottom
                val headerBottomY = headerLocation[1] + binding.layoutTitleHeader.height
                val topMargin = headerBottomY - parentLocation[1]

                // Calculate start margin from layoutTitleHeader's left
                val startMargin = headerLocation[0] - parentLocation[0]

                // Update frame_layout_main
                val params = binding.frameLayoutMain.layoutParams as RelativeLayout.LayoutParams

                val originalWidth = resources.getDimension(R.dimen.right_view_width)
                val dpToSubtract = 30 * resources.displayMetrics.density
                val viewWidth = (originalWidth - dpToSubtract).toInt()
                val viewHeight = (viewWidth * 9f / 16f).toInt()

                params.width = viewWidth
                params.height = viewHeight

                // Set calculated margins
                params.setMargins(startMargin, topMargin, 0, 0)

                // Remove previous alignment rules if any
                params.removeRule(RelativeLayout.ALIGN_PARENT_END)
                params.removeRule(RelativeLayout.BELOW)

                binding.frameLayoutMain.layoutParams = params
            }
            fullscreen = false
        } else {
            (binding.frameLayoutMain as ViewGroup).layoutTransition.enableTransitionType(LayoutTransition.CHANGING)
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            val params = binding.frameLayoutMain.layoutParams as RelativeLayout.LayoutParams
            params.width = ViewGroup.LayoutParams.MATCH_PARENT
            params.height = ViewGroup.LayoutParams.MATCH_PARENT
            params.setMargins(0, 0, 0, 0)
            binding.frameLayoutMain.setLayoutParams(params)
            fullscreen = true

            /*Handler(Looper.getMainLooper()).postDelayed({
                toggleFullScreen()
            }, 10000)*/
        }
    }


    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        Timber.d("onKeyDown: ${keyCode}, event: ${event}")
        if (event?.action == KeyEvent.ACTION_DOWN) {
            when (keyCode) {
                KeyEvent.KEYCODE_MENU -> {
                    val currentScreenWidth = binding.relativeLayoutOutermost.width.toDouble()
                    val currentScreenHeight = binding.relativeLayoutOutermost.height.toDouble()

                    /*animatePlayerView(
                        playerView = binding.frameLayoutMain,
                        rootLayout = binding.relativeLayoutOutermost,
                        scaleHeight = currentScreenHeight,
                        scaleWidth = currentScreenWidth
                    )*/
                    toggleFullScreen()
                }
                KeyEvent.KEYCODE_BACK -> {
                    /*if (isFullscreen) {
                        isFullscreen = toggleFullscreenPlayerView(binding.main, isFullscreen)
                        return true
                    }*/
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockRunnable)
        jsonData = arrayListOf()
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        fun launchActivity(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            startActivity(context, intent, null)
        }
    }
}