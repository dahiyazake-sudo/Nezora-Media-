package com.example.ui.components

import android.content.Context
import android.content.Intent

object ShareDeepLinkHelper {
  fun shareArticle(context: Context, headline: String, articleId: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, headline)
      putExtra(
        Intent.EXTRA_TEXT,
        "$headline\n\nRead the full story on Nezora Media:\nnezora://app/article/$articleId\nhttps://nezora.media/articles/$articleId"
      )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Story via"))
  }

  fun shareVideo(context: Context, title: String, videoId: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, title)
      putExtra(
        Intent.EXTRA_TEXT,
        "Watch \"$title\" exclusively on Nezora Media:\nnezora://app/video/$videoId"
      )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Video via"))
  }

  fun shareEvent(context: Context, title: String, date: String, venue: String, eventId: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, title)
      putExtra(
        Intent.EXTRA_TEXT,
        "Join me at $title!\nDate: $date\nVenue: $venue\n\nGet passes on Nezora Media:\nnezora://app/event/$eventId"
      )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Event via"))
  }

  fun shareCompetition(context: Context, title: String, compId: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, title)
      putExtra(
        Intent.EXTRA_TEXT,
        "Vote now for your favorite contestants in $title on Nezora Media:\nnezora://app/competition/$compId"
      )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Competition via"))
  }
}
