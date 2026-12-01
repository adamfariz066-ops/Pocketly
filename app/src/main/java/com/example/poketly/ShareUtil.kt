package com.example.poketly
import android.content.Context
import android.content.Intent
import android.widget.Toast

object ShareUtil {
    fun shareRecord(context: Context, record: SavedRecord?) {
        if (record == null) {
            Toast.makeText(context, R.string.no_record, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, record.shareText())
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_chooser)))
    }
}