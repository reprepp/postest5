package com.example.postest5150

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.postest5150.model.Post
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter
    private val posts = mutableListOf<Post>()

    companion object {
        const val ADD_POST_REQUEST = 100
        const val EDIT_POST_REQUEST = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //  Temukan View
        val rvStories = findViewById<RecyclerView>(R.id.rvStories)
        val rvPosts = findViewById<RecyclerView>(R.id.rvPosts)
        val btnAdd = findViewById<FloatingActionButton>(R.id.btnAdd)

        //  Dummy data untuk story (profil di atas)
        val storyList = listOf(
            Story("intan_dwi", R.drawable.ic_person),
            Story("minda_04", R.drawable.ic_person),
            Story("rubi_community", R.drawable.ic_person),
            Story("rizka", R.drawable.ic_person),
            Story("amel", R.drawable.ic_person),
            Story("yusuf", R.drawable.ic_person),
            Story("putra_07", R.drawable.ic_person)
        )

        //  Inisialisasi StoryAdapter (horizontal)
        storyAdapter = StoryAdapter(storyList)
        rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvStories.adapter = storyAdapter

        //  Inisialisasi PostAdapter (vertikal)
        postAdapter = PostAdapter(
            posts,
            onEditClicked = { post, position ->
                val intent = Intent(this, AddPostActivity::class.java).apply {
                    putExtra("isEdit", true)
                    putExtra("position", position)
                    putExtra("username", post.username)
                    putExtra("caption", post.caption)
                    putExtra("imageUri", post.imageUri.toString())
                }
                startActivityForResult(intent, EDIT_POST_REQUEST)
            },
            onDeleteClicked = { position ->
                posts.removeAt(position)
                postAdapter.notifyItemRemoved(position)

                // Popup “Postingan dihapus”
                Snackbar.make(findViewById(android.R.id.content), "Postingan dihapus", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(getColor(R.color.blue_accent))
                    .setTextColor(getColor(android.R.color.white))
                    .show()
            }
        )

        rvPosts.layoutManager = LinearLayoutManager(this)
        rvPosts.adapter = postAdapter

        //  Tombol tambah post
        btnAdd.setOnClickListener {
            val intent = Intent(this, AddPostActivity::class.java)
            startActivityForResult(intent, ADD_POST_REQUEST)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && data != null) {
            val username = data.getStringExtra("username")
            val caption = data.getStringExtra("caption")
            val imageUri = data.getStringExtra("imageUri")
            val position = data.getIntExtra("position", -1)

            when (requestCode) {
                ADD_POST_REQUEST -> {
                    if (username != null && caption != null && imageUri != null) {
                        posts.add(Post(username, caption, Uri.parse(imageUri)))
                        postAdapter.notifyItemInserted(posts.size - 1)

                        // post baru ditambahkan
                        Snackbar.make(findViewById(android.R.id.content), "Postingan baru ditambahkan", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(getColor(R.color.blue_accent))
                            .setTextColor(getColor(android.R.color.white))
                            .show()
                    }
                }

                EDIT_POST_REQUEST -> {
                    if (username != null && caption != null && imageUri != null && position != -1) {
                        posts[position] = Post(username, caption, Uri.parse(imageUri))
                        postAdapter.notifyItemChanged(position)

                        // “Post diperbarui”
                        Snackbar.make(findViewById(android.R.id.content), "Post diperbarui", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(getColor(R.color.blue_accent))
                            .setTextColor(getColor(android.R.color.white))
                            .show()
                    }
                }
            }
        }
    }
}
