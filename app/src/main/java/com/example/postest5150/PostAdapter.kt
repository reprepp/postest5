package com.example.postest5150

import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.postest5150.model.Post

class PostAdapter(
    private val posts: MutableList<Post>,
    private val onEditClicked: (Post, Int) -> Unit,
    private val onDeleteClicked: (Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.tvUsername)  // Tambahkan ini
        val caption: TextView = view.findViewById(R.id.tvCaption)
        val image: ImageView = view.findViewById(R.id.ivPost)
        val btnMenu: ImageView = view.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        // Pastikan username tampil
        holder.username.text = post.username
        holder.caption.text = post.caption
        holder.image.setImageURI(post.imageUri)

        // Tombol titik tiga (menu edit/hapus)
        holder.btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(view.context, holder.btnMenu)
            popup.menuInflater.inflate(R.menu.menu_post, popup.menu)

            popup.setOnMenuItemClickListener { item: MenuItem ->
                when (item.itemId) {
                    R.id.action_edit -> {
                        onEditClicked(post, position)
                        true
                    }
                    R.id.action_delete -> {
                        onDeleteClicked(position)
                        Toast.makeText(view.context, "Postingan berhasil dihapus", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun getItemCount() = posts.size
}
