package ru.martuanov.menu.adapter
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import ru.martuanov.menu.R
import ru.martuanov.menu.Util.FormateUtils
import ru.martuanov.menu.databinding.CardPostBinding
import ru.martuanov.menu.databinding.ItemVideoBinding
import ru.martuanov.menu.dto.Post
import java.text.DecimalFormat


class PostViewHolder(
    private val binding: CardPostBinding,
    private val listener: OnPostInteractionListener
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(post: Post) {
        binding.apply {
            author.text = post.author
            published.text = post.published
            content.text = post.content

            like.isChecked = post.likedByMe
            like.text = FormateUtils.formatCount(post.likes)
            share.text = FormateUtils.formatCount(post.shares)
            views.text = FormateUtils.formatCount(post.views)

            // Обработка видео
            if (post.video.isNullOrBlank()) {
                // Если видео нет, скрываем контейнер
                videoContainer.removeAllViews()
                videoContainer.visibility = View.GONE
            } else {
                // Если видео есть, показываем контейнер и наполняем его
                videoContainer.visibility = View.VISIBLE
                videoContainer.removeAllViews()

                // Инфлейтим layout видео
                val videoBinding = ItemVideoBinding.inflate(
                    LayoutInflater.from(itemView.context),
                    videoContainer,
                    true
                )

                // Устанавливаем текст видео (можно показать короткую ссылку)
                videoBinding.videoUrl.text = post.video

                // Обработка клика на весь блок видео
                videoContainer.setOnClickListener {
                    openVideo(post.video!!)
                }
            }

            root.setOnClickListener {
                listener.onPostClick(post)
            }
            fun View.stopPropagation() {
                isClickable = true
                setOnClickListener {}
            }

            // Обработчики для интерактивных элементов должны вызывать stopPropagation
            // чтобы не срабатывал клик на root
            like.setOnClickListener {
                listener.onLike(post)
                it.stopPropagation()  // предотвращаем всплытие события
            }

            share.setOnClickListener {
                listener.onShare(post)
                it.stopPropagation()
            }

            avatar.setOnClickListener {
                listener.onAvatarClick(post)
                it.stopPropagation()
            }

            menu.setOnClickListener { view ->
                showPopupMenu(view, post)
                // menu не должен вызывать onPostClick
            }
        }
    }


    private fun openVideo(videoUrl: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))

        // Получаем список приложений, которые могут обработать Intent
        val packageManager = itemView.context.packageManager
        val activities = packageManager.queryIntentActivities(intent, 0)

        // Логируем результат
        Log.d("VideoIntent", "queryIntentActivities: $activities")

        val resolveInfo = intent.resolveActivity(packageManager)
        Log.d("VideoIntent", "resolveActivity: $resolveInfo")
    }

    private fun showPopupMenu(anchor: View, post: Post) {
        PopupMenu(anchor.context, anchor).apply {
            // Загружаем меню из ресурса
            inflate(R.menu.post_menu)

            // Обрабатываем выбор пунктов
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.edit -> {
                        listener.onEdit(post)
                        true
                    }

                    R.id.remove -> {
                        listener.onRemove(post)
                        true
                    }

                    else -> false
                }
            }
            show()
        }
    }
}