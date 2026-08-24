package com.example.ui.screens.article

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Article
import com.example.data.model.Comment
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShareDeepLinkHelper
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val articles by viewModel.articles.collectAsState()
  val commentsMap by viewModel.comments.collectAsState()

  val article = remember(articles, uiState.activeArticleId) {
    articles.firstOrNull { it.id == uiState.activeArticleId } ?: articles.firstOrNull()
  }

  if (article == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Article not found")
    }
    return
  }

  val comments = commentsMap[article.id] ?: emptyList()
  var commentText by remember { mutableStateOf("") }
  var replyingToCommentId by remember { mutableStateOf<String?>(null) }
  var showReportDialog by remember { mutableStateOf<String?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = article.category,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.testTag("article_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        },
        actions = {
          IconButton(
            onClick = { viewModel.toggleArticleBookmark(article.id) },
            modifier = Modifier.testTag("article_bookmark_top_btn")
          ) {
            Icon(
              imageVector = if (article.isBookmarkedByMe) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = "Bookmark",
              tint = if (article.isBookmarkedByMe) NezoraGold else MaterialTheme.colorScheme.onSurface
            )
          }

          IconButton(
            onClick = {
              ShareDeepLinkHelper.shareArticle(context, article.headline, article.id)
            },
            modifier = Modifier.testTag("article_share_top_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "Share"
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
          if (replyingToCommentId != null) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Replying to comment...",
                style = MaterialTheme.typography.labelSmall,
                color = NezoraCrimson
              )
              Text(
                text = "Cancel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { replyingToCommentId = null }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = commentText,
              onValueChange = { commentText = it },
              placeholder = { Text("Share your thoughts...") },
              modifier = Modifier
                .weight(1f)
                .testTag("comment_input_field"),
              shape = RoundedCornerShape(24.dp),
              maxLines = 3,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NezoraCrimson,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
              )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
              onClick = {
                if (commentText.isNotBlank()) {
                  viewModel.addComment(article.id, commentText, replyingToCommentId)
                  commentText = ""
                  replyingToCommentId = null
                }
              },
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (commentText.isNotBlank()) NezoraCrimson else MaterialTheme.colorScheme.surfaceVariant)
                .testTag("send_comment_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Post Comment",
                tint = if (commentText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    },
    modifier = modifier
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(bottom = 24.dp)
    ) {
      // Cover Image
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
        ) {
          AsyncImage(
            model = article.coverImageUrl,
            contentDescription = article.headline,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        }
      }

      // Article Header Info
      item {
        Column(modifier = Modifier.padding(16.dp)) {
          CategoryBadge(name = article.category, isHighlight = true)

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = article.headline,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )

          if (article.subheadline.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = article.subheadline,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Author & Publication info row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AsyncImage(
              model = article.authorAvatarUrl,
              contentDescription = article.authorName,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = article.authorName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Published ${article.publishedAt} • ${article.readTimeMinutes} min read",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            // Stats badge
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Visibility,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${article.viewCount}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // Body Content
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Text(
            text = article.content,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp,
            color = MaterialTheme.colorScheme.onBackground
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Embedded images if available
          if (article.embeddedImageUrls.isNotEmpty()) {
            article.embeddedImageUrls.forEach { imgUrl ->
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(200.dp)
                  .padding(vertical = 8.dp)
                  .clip(RoundedCornerShape(12.dp))
              ) {
                AsyncImage(
                  model = imgUrl,
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
            }
          }

          // Tags Row
          if (article.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              article.tags.forEach { tag ->
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(20.dp)
                ) {
                  Text(
                    text = "#$tag",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          // Interaction Bar (Like, Share, Bookmark)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Like Button
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clickable { viewModel.toggleArticleLike(article.id) }
                .testTag("article_like_button")
            ) {
              Icon(
                imageVector = if (article.isLikedByMe) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Like",
                tint = if (article.isLikedByMe) NezoraCrimson else MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${article.likesCount}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (article.isLikedByMe) NezoraCrimson else MaterialTheme.colorScheme.onSurface
              )
            }

            // Comments Count
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = "Comments",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${comments.size}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            // Share Button
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable {
                ShareDeepLinkHelper.shareArticle(context, article.headline, article.id)
              }
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Share",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      // Comments Section Header
      item {
        Spacer(modifier = Modifier.height(16.dp))
        SectionHeader(
          title = "Comments (${comments.size})",
          subtitle = "Join the conversation with the Nezora community"
        )
      }

      // Comments List
      if (comments.isEmpty()) {
        item {
          Text(
            text = "No comments yet. Be the first to share your perspective!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
          )
        }
      } else {
        items(comments, key = { it.id }) { comment ->
          CommentItemView(
            comment = comment,
            onLikeClick = { viewModel.toggleCommentLike(article.id, comment.id) },
            onReplyClick = { replyingToCommentId = comment.id },
            onReportClick = { showReportDialog = comment.id },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
          )
        }
      }

      // Related Stories
      item {
        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader(
          title = "Related Stories",
          subtitle = "More from ${article.category}"
        )
      }

      val related = articles.filter { it.id != article.id && it.category == article.category }.take(3)
      val displayRelated = if (related.isNotEmpty()) related else articles.filter { it.id != article.id }.take(3)

      items(displayRelated, key = { "rel_${it.id}" }) { relatedArticle ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { viewModel.openArticleDetail(relatedArticle.id) }
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AsyncImage(
              model = relatedArticle.coverImageUrl,
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = relatedArticle.headline,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = relatedArticle.publishedAt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }
  }

  // Report dialog
  if (showReportDialog != null) {
    AlertDialog(
      onDismissRequest = { showReportDialog = null },
      title = { Text("Report Inappropriate Content") },
      text = {
        Text("Are you sure you want to flag this comment for violation of community standards?")
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.reportComment(article.id, showReportDialog!!)
            showReportDialog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson)
        ) {
          Text("Flag Comment", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showReportDialog = null }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
fun CommentItemView(
  comment: Comment,
  onLikeClick: () -> Unit,
  onReplyClick: () -> Unit,
  onReportClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant
    ),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          AsyncImage(
            model = comment.authorAvatar,
            contentDescription = comment.authorName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = comment.authorName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Text(
          text = comment.timestamp,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = comment.content,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onLikeClick() }
          ) {
            Icon(
              imageVector = if (comment.isLikedByMe) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Like",
              tint = if (comment.isLikedByMe) NezoraCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${comment.likesCount}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Spacer(modifier = Modifier.width(16.dp))

          Text(
            text = "Reply",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onReplyClick() }
          )
        }

        IconButton(
          onClick = onReportClick,
          modifier = Modifier.size(24.dp)
        ) {
          Icon(
            imageVector = Icons.Outlined.Flag,
            contentDescription = "Report",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      // Nested Replies
      if (comment.replies.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
              shape = RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
        ) {
          comment.replies.forEach { reply ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.Top
            ) {
              AsyncImage(
                model = reply.authorAvatar,
                contentDescription = null,
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column {
                Text(
                  text = reply.authorName,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
                Text(
                  text = reply.content,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
      }
    }
  }
}
