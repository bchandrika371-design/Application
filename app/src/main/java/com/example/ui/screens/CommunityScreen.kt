package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.CommunityPostEntity
import com.example.data.model.PostCommentEntity
import com.example.data.model.UserAccountEntity
import com.example.ui.components.BotanicalPillBadge
import kotlinx.coroutines.flow.Flow

@Composable
fun CommunityScreen(
    activeAccount: UserAccountEntity?,
    posts: List<CommunityPostEntity>,
    commentsFlowProvider: (Int) -> Flow<List<PostCommentEntity>>,
    onOpenAccountDialog: () -> Unit,
    onPublishVideoPost: (caption: String, plantTag: String, careTip: String, videoUri: String) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onToggleRepost: (CommunityPostEntity) -> Unit,
    onAddComment: (postId: Int, text: String) -> Unit
) {
    val context = LocalContext.current
    var showComposerDialog by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<CommunityPostEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Gardener Account Bar + Post Video CTA
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(activeAccount?.avatarColorHex ?: 0xFF1E5631L)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (activeAccount?.fullName ?: "G").take(1).uppercase(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = activeAccount?.fullName ?: "Gardener",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${activeAccount?.handle ?: "@gardener"} • ${activeAccount?.city ?: "India"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAccountDialog,
                            modifier = Modifier.testTag("community_switch_account_button")
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Account")
                        }
                    }

                    if (!activeAccount?.bio.isNullOrBlank()) {
                        Text(
                            text = activeAccount!!.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { showComposerDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("post_gardening_video_button")
                    ) {
                        Icon(Icons.Default.VideoCall, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Post Gardening Video")
                    }
                }
            }
        }

        item {
            Text(
                text = "Gardening Video Community",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(posts, key = { it.id }) { post ->
            CommunityPostCard(
                post = post,
                onLike = { onToggleLike(post) },
                onComment = { activeCommentPost = post },
                onRepost = { onToggleRepost(post) },
                onShare = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Vriksha Care — ${post.plantTag}")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${post.authorName} (${post.authorCity}) shared a gardening video on ${post.plantTag}:\n\n\"${post.caption}\"\n\nTip: ${post.careTip}"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share gardening post"))
                }
            )
        }
    }

    if (showComposerDialog) {
        PostVideoDialog(
            onPublish = { caption, plantTag, careTip, videoUri ->
                onPublishVideoPost(caption, plantTag, careTip, videoUri)
                showComposerDialog = false
            },
            onDismiss = { showComposerDialog = false }
        )
    }

    activeCommentPost?.let { post ->
        CommentsBottomSheet(
            post = post,
            commentsFlow = commentsFlowProvider(post.id),
            onAddComment = { text -> onAddComment(post.id, text) },
            onDismiss = { activeCommentPost = null }
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPostEntity,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onRepost: () -> Unit,
    onShare: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!post.repostedByName.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, top = 10.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Repeat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Reposted by ${post.repostedByName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Author row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(top = if (post.repostedByName.isNullOrBlank()) 14.dp else 0.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = post.authorName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${post.authorHandle} • ${post.authorCity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                BotanicalPillBadge(
                    text = post.plantTag,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Video Player or Sample Reel Showcase
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF101712))
                    .clickable { isPlaying = !isPlaying }
            ) {
                if (!post.videoUri.isNullOrBlank()) {
                    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.parse(post.videoUri))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    if (isPlaying) start() else seekTo(100)
                                }
                                videoViewRef = this
                            }
                        },
                        update = { view ->
                            if (isPlaying && !view.isPlaying) {
                                view.start()
                            } else if (!isPlaying && view.isPlaying) {
                                view.pause()
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_community_garden_reel),
                        contentDescription = "Gardening reel preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.58f),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause video" else "Play video",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (!post.videoUri.isNullOrBlank()) {
                                if (isPlaying) "Playing Video" else "Tap to Play Video"
                            } else {
                                if (isPlaying) "Garden Reel Playing" else "Garden Care Reel"
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(post.caption, style = MaterialTheme.typography.bodyMedium)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tip: ${post.careTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))

            // Like, Comment, Repost, Share Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActionIconTextButton(
                    icon = if (post.isLikedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    label = "${post.likesCount}",
                    tint = if (post.isLikedByMe) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDesc = "Like post",
                    testTag = "like_post_button_${post.id}",
                    onClick = onLike
                )
                ActionIconTextButton(
                    icon = Icons.AutoMirrored.Filled.Comment,
                    label = "${post.commentsCount}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDesc = "Comment on post",
                    testTag = "comment_post_button_${post.id}",
                    onClick = onComment
                )
                ActionIconTextButton(
                    icon = Icons.Default.Repeat,
                    label = "${post.repostsCount}",
                    tint = if (post.isRepostedByMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDesc = "Repost",
                    testTag = "repost_button_${post.id}",
                    onClick = onRepost
                )
                ActionIconTextButton(
                    icon = Icons.Default.Share,
                    label = "Share",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDesc = "Share post",
                    testTag = "share_post_button_${post.id}",
                    onClick = onShare
                )
            }
        }
    }
}

@Composable
private fun ActionIconTextButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = tint, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PostVideoDialog(
    onPublish: (caption: String, plantTag: String, careTip: String, videoUri: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedVideoUri by remember { mutableStateOf<String?>(null) }
    var caption by remember { mutableStateOf("") }
    var plantTag by remember { mutableStateOf("") }
    var careTip by remember { mutableStateOf("") }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedVideoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Gardening Video", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_gardening_video_button")
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (selectedVideoUri == null) "Select Video from Gallery" else "Video Selected ✓")
                }

                OutlinedTextField(
                    value = plantTag,
                    onValueChange = { plantTag = it },
                    label = { Text("Plant Name (e.g. Rama Tulsi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("post_plant_tag_input")
                )
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Share what's growing in your garden...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("post_caption_input")
                )
                OutlinedTextField(
                    value = careTip,
                    onValueChange = { careTip = it },
                    label = { Text("Care / Soil / Fertilizer Tip") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (caption.isNotBlank() && selectedVideoUri != null) {
                        onPublish(caption, plantTag, careTip, selectedVideoUri!!)
                    }
                },
                enabled = caption.isNotBlank() && selectedVideoUri != null,
                modifier = Modifier.testTag("publish_video_post_button")
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    post: CommunityPostEntity,
    commentsFlow: Flow<List<PostCommentEntity>>,
    onAddComment: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var newComment by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Comments (${comments.size})", style = MaterialTheme.typography.titleLarge)

            if (comments.isEmpty()) {
                Text(
                    text = "Be the first gardener to share a tip or compliment!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${comment.authorName} ${comment.authorHandle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = comment.commentText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newComment,
                    onValueChange = { newComment = it },
                    placeholder = { Text("Add a comment...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_text_input")
                )
                IconButton(
                    onClick = {
                        if (newComment.isNotBlank()) {
                            onAddComment(newComment)
                            newComment = ""
                        }
                    },
                    enabled = newComment.isNotBlank(),
                    modifier = Modifier.testTag("send_comment_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
