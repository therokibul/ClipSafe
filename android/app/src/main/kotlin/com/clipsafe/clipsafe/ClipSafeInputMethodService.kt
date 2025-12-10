package com.clipsafe.clipsafe

import com.clipsafe.clipsafe.R
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.database.sqlite.SQLiteDatabase
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import android.provider.Settings
import java.io.File

class ClipSafeInputMethodService : InputMethodService() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ClipAdapter
    private lateinit var mainView: View
    private var lastThemeMode: String = "system"
    private var isKeyboardVisible = false

    override fun onCreateInputView(): View {
        lastThemeMode = getThemeMode()
        val context = getThemedContext(lastThemeMode)
        mainView = LayoutInflater.from(context).inflate(R.layout.service_keyboard, null)
        
        // Initialize View components...
        // Need to extract initialization to a helper method since we might re-inflate
        initializeLayout(mainView)
        
        return mainView
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting) // Pass arguments correctly
        
        val currentTheme = getThemeMode()
        if (currentTheme != lastThemeMode) {
            lastThemeMode = currentTheme
            val context = getThemedContext(currentTheme)
            mainView = LayoutInflater.from(context).inflate(R.layout.service_keyboard, null)
            initializeLayout(mainView)
            setInputView(mainView)
        }
        
        isKeyboardVisible = true
        loadClips()
        applyHeight()
    }

    private fun getThemedContext(themeMode: String): Context {
        if (themeMode == "system") return this
        
        val config = android.content.res.Configuration(resources.configuration)
        when (themeMode) {
            "dark" -> config.uiMode = (config.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or android.content.res.Configuration.UI_MODE_NIGHT_YES
            "light" -> config.uiMode = (config.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or android.content.res.Configuration.UI_MODE_NIGHT_NO
        }
        return createConfigurationContext(config)
    }
    
    private fun getThemeMode(): String {
        return ClipSafeDbHelper(this).getThemeMode()
    }
    
    private fun initializeLayout(view: View) {
        recyclerView = view.findViewById(R.id.recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ClipAdapter { content -> commitClip(content) }
        recyclerView.adapter = adapter

        val btnSwitch = view.findViewById<View>(R.id.btn_switch_keyboard)
        btnSwitch.setOnClickListener {
            val imeManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imeManager.showInputMethodPicker()
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        isKeyboardVisible = false
    }

    private fun loadClips() {
        val dbHelper = ClipSafeDbHelper(this)
        val clips = dbHelper.getAllClips()
        adapter.setClips(clips)
    }
    
    private fun applyHeight() {
        try {
            val dbHelper = ClipSafeDbHelper(this)
            val heightDp = dbHelper.getKeyboardHeight()
            val density = resources.displayMetrics.density
            val heightPx = (heightDp * density).toInt()

            val params = mainView.layoutParams
            if (params == null) {
                mainView.layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    heightPx
                )
            } else {
                params.height = heightPx
                mainView.layoutParams = params
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun commitClip(content: String) {
        val inputConnection = currentInputConnection
        inputConnection?.commitText(content, 1)
    }

    // Data Class
    data class Clip(val content: String, val timestamp: String, val title: String? = null)

    // Adapter
    inner class ClipAdapter(
        private val onClick: (String) -> Unit
    ) : RecyclerView.Adapter<ClipAdapter.ClipViewHolder>() {

        private var clips: List<Clip> = emptyList()

        fun setClips(newClips: List<Clip>) {
            clips = newClips
            notifyDataSetChanged()
        }

        inner class ClipViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvTitle: TextView = itemView.findViewById(R.id.tv_title)
            val tvContent: TextView = itemView.findViewById(R.id.tv_content)
            val tvTime: TextView = itemView.findViewById(R.id.tv_time)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClipViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_clip, parent, false)
            return ClipViewHolder(view)
        }

        override fun onBindViewHolder(holder: ClipViewHolder, position: Int) {
            val clip = clips[position]
            holder.tvContent.text = clip.content
            
            if (!clip.title.isNullOrEmpty()) {
                holder.tvTitle.text = clip.title
                holder.tvTitle.visibility = View.VISIBLE
            } else {
                holder.tvTitle.visibility = View.GONE
            }
            
            // Only show time if valid or hide it
            holder.tvTime.text = "" 
            
            holder.itemView.setOnClickListener {
                onClick(clip.content)
            }
        }

        override fun getItemCount() = clips.size
    }

    // DB Helper Class
    class ClipSafeDbHelper(private val context: Context) : android.database.sqlite.SQLiteOpenHelper(context, "clipsafe.db", null, 3) {
        override fun onCreate(db: android.database.sqlite.SQLiteDatabase) {}
        override fun onUpgrade(db: android.database.sqlite.SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

        override fun getReadableDatabase(): SQLiteDatabase {
            val dbPath = context.getDatabasePath("clipsafe.db")
            if (dbPath.exists()) {
                 return SQLiteDatabase.openDatabase(dbPath.path, null, SQLiteDatabase.OPEN_READONLY)
            }
            return super.getReadableDatabase()
        }

        fun getAllClips(): List<Clip> {
            val list = mutableListOf<Clip>()
            try {
                 val db = this.readableDatabase
                 // Using rawQuery to be safe against schema changes if possible, or just standard query
                 val cursor = db.rawQuery("SELECT content, timestamp, title FROM clips ORDER BY is_pinned DESC, timestamp DESC", null)
                 if (cursor.moveToFirst()) {
                     do {
                         // Safe check column indices
                         val contentIdx = cursor.getColumnIndex("content")
                         val timeIdx = cursor.getColumnIndex("timestamp")
                         val titleIdx = cursor.getColumnIndex("title")
                         
                         if (contentIdx != -1) {
                             val content = cursor.getString(contentIdx)
                             val time = if (timeIdx != -1) cursor.getString(timeIdx) else ""
                             val title = if (titleIdx != -1) cursor.getString(titleIdx) else null
                             list.add(Clip(content, time, title))
                         }
                     } while (cursor.moveToNext())
                 }
                 cursor.close()
            } catch (e: Exception) {
                // Ignore DB errors
                e.printStackTrace()
            }
            return list
        }
        
        fun getKeyboardHeight(): Double {
            var height = 250.0
            try {
                val db = this.readableDatabase
                val cursor = db.rawQuery("SELECT value FROM settings WHERE key = 'keyboard_height'", null)
                if (cursor.moveToFirst()) {
                     val value = cursor.getString(0)
                     height = value.toDoubleOrNull() ?: 250.0
                }
                cursor.close()
            } catch (e: Exception) {
                // Table might not exist
            }
            return height
        }
        
        fun getThemeMode(): String {
            var mode = "system"
            try {
                val db = this.readableDatabase
                val cursor = db.rawQuery("SELECT value FROM settings WHERE key = 'theme_mode'", null)
                if (cursor.moveToFirst()) {
                     mode = cursor.getString(0) ?: "system"
                }
                cursor.close()
            } catch (e: Exception) {
                // Table might not exist
            }
            return mode
        }
    }
}
