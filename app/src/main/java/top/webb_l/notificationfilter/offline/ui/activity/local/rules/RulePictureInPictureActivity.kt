package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.app.PictureInPictureParams
import android.graphics.Point
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.Display
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import top.webb_l.notificationfilter.offline.R

class RulePictureInPictureActivity : AppCompatActivity() {
    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rule_picture_in_picture)
//        enterPictureInPictureMode()
//        setPictureInPictureParams(
//            PictureInPictureParams.Builder()
//                .setSeamlessResizeEnabled(false)
//                .setAutoEnterEnabled(true)
//                .build()
//        )
        val d: Display = windowManager
            .defaultDisplay
        val p = Point()
        d.getSize(p)
        val width: Int = p.x
        val height: Int = p.y
        val ratio = Rational(width, height)
        val pip_Builder = PictureInPictureParams.Builder()
        pip_Builder.setAspectRatio(ratio).build()
        enterPictureInPictureMode(pip_Builder.build())

    }
}