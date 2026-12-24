package com.janeullah.textextractorfrommedia.adapter

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.janeullah.textextractorfrommedia.R
import com.janeullah.textextractorfrommedia.activity.AnalyzedImageActivity
import com.janeullah.textextractorfrommedia.constants.IntentNames
import com.janeullah.textextractorfrommedia.constants.RecognizableTypes
import com.janeullah.textextractorfrommedia.data.ImageInformation
import com.bumptech.glide.Glide
import com.janeullah.textextractorfrommedia.util.getTempFile
import com.janeullah.textextractorfrommedia.viewholder.ImageViewHolder
import java.io.FileOutputStream


class ImageViewAdapter(private val activity: AppCompatActivity, private var tweetMedia: ArrayList<ImageInformation>) : RecyclerView.Adapter<ImageViewHolder>() {

    // Create new views (invoked by the layout manager)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {// create a new view
        val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.image_row_item, parent, false)
        // set the view's size, margins, paddings and layout parameters

        return ImageViewHolder(view)
    }

    override fun getItemCount(): Int {
        return tweetMedia.size
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val tweetMediaItem = tweetMedia[position]

        //https://github.com/TWiStErRob/glide-support/blob/master/src/glide4/java/com/bumptech/glide/supportapp/random/__quicky/QuickFragment.java
        //https://github.com/bumptech/glide/wiki/Custom-targets
        //https://github.com/TWiStErRob/glide-support/blob/master/src/main/java/com/bumptech/glide/supportapp/GlideRecyclerFragment.java
        //https://github.com/TWiStErRob/glide-support/tree/master/src/main/java/com/bumptech/glide/supportapp
        //https://github.com/bumptech/glide/issues/428
        Glide.with(activity)
                .load(tweetMediaItem.imageUrl)
                .apply(RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                        .fitCenter()
                        //.placeholder(R.drawable.glide_placeholder) //placeholder size can mess with the image display. smh
                        //.fallback(R.drawable.glide_fallback)
                        .error(R.drawable.glide_error)
                )
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(e: GlideException?, model: Any, target: Target<Drawable>,
                                              isFirstResource: Boolean): Boolean {
                        return false
                    }

                    override fun onResourceReady(resource: Drawable, model: Any, target: Target<Drawable>,
                                                 dataSource: DataSource, isFirstResource: Boolean): Boolean {
                        //do something with the bitmap if you so desire!
                        //tweetMediaItem.drawable = resource
                        return false
                    }
                })
                .into(holder.imageView)

        holder.imageView.contentDescription = activity.getString(R.string.image_for_recognition)
        holder.imageView.setOnClickListener { selected ->
            selected.isEnabled = false
            activity.lifecycleScope.launch {
                try {
                    val file = withContext(Dispatchers.IO) {
                        val request = Glide.with(activity.applicationContext).asBitmap()
                            .load(tweetMediaItem.imageUrl).fitCenter().submit(4096, 4096)
                        try {
                            val bitmap = request.get()
                            val output = getTempFile(activity, tweetMediaItem.imageUrl)
                            FileOutputStream(output).use { stream ->
                                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream))
                            }
                            output
                        } finally { Glide.with(activity.applicationContext).clear(request) }
                    }
                    tweetMediaItem.cachedUrlName = file.name
                    tweetMediaItem.cachedAbsolutePath = file.path
                    activity.startActivity(Intent(activity, AnalyzedImageActivity::class.java).apply {
                        putExtra(IntentNames.PARSE_MODE, RecognizableTypes.IMAGE.text)
                        putExtra(IntentNames.TWEET_MEDIA_ITEM, tweetMediaItem)
                        putParcelableArrayListExtra(IntentNames.TWEET_MEDIA_LIST, tweetMedia)
                    })
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { Toast.makeText(activity, R.string.image_unavailable, Toast.LENGTH_SHORT).show() }
                finally { selected.isEnabled = true }
            }
        }
    }
}
