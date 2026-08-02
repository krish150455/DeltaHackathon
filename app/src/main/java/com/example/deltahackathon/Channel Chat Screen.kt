package com.example.deltahackathon

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun ChannelChatScreen(
    navController: NavController,
    viewmodel: DTeamsViewmodel
) {

    val myId by viewmodel.id.collectAsState()

    val BASE_URL = "http://192.168.1.5:8000/"

    val channelId by viewmodel.currentChannelId.collectAsState()

    val channel by viewmodel.getChannel(channelId).collectAsState(
        initial = Channel(
            id = 0,
            team_id = 0,
            name = ""
        )
    )

    val messages by viewmodel.UIChannelMessages.collectAsState()

    val context = LocalContext.current

    val listState = rememberLazyListState()

    val scope = rememberCoroutineScope()

    var textMessage by remember {
        mutableStateOf("")
    }

    var replyMessage by remember {
        mutableStateOf<CMessageWithReply?>(null)
    }

    var showEditDialog by remember {
        mutableStateOf(false)
    }

    var editText by remember {
        mutableStateOf("")
    }

    var editingMessage by remember {
        mutableStateOf<CMessageWithReply?>(null)
    }

    val maxDragDistance = 300f
    val replyThreshold = 70f

    val imageLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri?.let {

                viewmodel.sendCImage(
                    it,
                    replyMessage?.message?.id
                )

                textMessage = ""
                replyMessage = null

            }

        }

    val documentLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri?.let {

                viewmodel.sendCDocument(
                    it,
                    replyMessage?.message?.id
                )

                textMessage = ""
                replyMessage = null

            }

        }

    LaunchedEffect(channelId) {

        if (channelId != 0) {

            viewmodel.syncChannelMessages(channelId)

        }

    }

    LaunchedEffect(messages.size) {

        if (messages.isNotEmpty()) {

            listState.animateScrollToItem(0)

        }

    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF6264A7))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {

                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    null,
                    tint = Color.White
                )

            }

            Text(
                text = channel.name,
                modifier = Modifier.weight(1f),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            IconButton(
                onClick = {

                    navController.navigate("audioCall")

                }
            ) {

                Icon(
                    Icons.Rounded.Call,
                    null,
                    tint = Color.White
                )

            }

            IconButton(
                onClick = {

                    navController.navigate("videoCall")

                }
            ) {

                Icon(
                    Icons.Rounded.Videocam,
                    null,
                    tint = Color.White
                )

            }

        }

        val pinnedMessages = remember(messages) {
            messages.filter { it.message.is_pinned }
        }

        if (pinnedMessages.isNotEmpty()) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {

                Column(
                    modifier = Modifier.padding(10.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = Color(0xFF6264A7)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Pinned Messages",
                            color = Color(0xFF6264A7),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                    }

                    Spacer(Modifier.height(8.dp))

                    pinnedMessages.forEach { pinned ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(8.dp)
                            ) {

                                Text(
                                    text = pinned.user.username,
                                    color = Color(0xFF6264A7),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )

                                Spacer(Modifier.height(2.dp))

                                when (pinned.message.message_type) {

                                    "text" -> {

                                        Text(
                                            text = pinned.message.content ?: "",
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                    }

                                    "image" -> {

                                        Text(
                                            text = "📷 Image",
                                            maxLines = 1
                                        )

                                    }

                                    "document" -> {

                                        Text(
                                            text = pinned.message.file_url
                                                ?.substringAfterLast("/")
                                                ?: "Document",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                    }

                                }

                            }

                        }

                    }

                }

            }

        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = true,
            state = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            items(messages) { msg ->

                val isMine = msg.message.sender_id == myId

                var expanded by remember {
                    mutableStateOf(false)
                }

                val offsetX = remember {
                    Animatable(0f)
                }

                val bubbleShape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMine) 16.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 16.dp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset {
                            IntOffset(
                                offsetX.value.roundToInt(),
                                0
                            )
                        }
                        .pointerInput(Unit) {

                            detectHorizontalDragGestures(

                                onDragEnd = {

                                    if (kotlin.math.abs(offsetX.value) >= replyThreshold) {

                                        replyMessage = msg

                                    }

                                    scope.launch {

                                        offsetX.animateTo(
                                            0f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy
                                            )
                                        )

                                    }

                                },

                                onHorizontalDrag = { change, drag ->

                                    change.consume()

                                    val min =
                                        if (isMine)
                                            -maxDragDistance
                                        else
                                            0f

                                    val max =
                                        if (isMine)
                                            0f
                                        else
                                            maxDragDistance

                                    scope.launch {

                                        offsetX.snapTo(
                                            (offsetX.value + drag)
                                                .coerceIn(min, max)
                                        )

                                    }

                                }

                            )

                        },
                    contentAlignment =
                        if (isMine)
                            Alignment.CenterEnd
                        else
                            Alignment.CenterStart
                ) {

                    Card(
                        shape = bubbleShape,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .widthIn(max = 330.dp)
                    ) {

                        Column(
                            modifier = Modifier
                                .background(
                                    if (isMine)
                                        Color(0xFFE7E8FD)
                                    else
                                        Color.White
                                )
                                .padding(10.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {

                                if (!isMine) {

                                    Text(
                                        text = msg.user.username,
                                        color = Color(0xFF6264A7),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )

                                } else {

                                    Spacer(Modifier)

                                }

                                Box {

                                    IconButton(
                                        onClick = {
                                            expanded = true
                                        }
                                    ) {

                                        Icon(
                                            Icons.Default.MoreVert,
                                            contentDescription = null
                                        )

                                    }

                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = {
                                            expanded = false
                                        }
                                    ) {

                                        if (
                                            msg.message.message_type == "text"
                                            && isMine
                                            && !msg.message.is_deleted
                                        ) {

                                            DropdownMenuItem(
                                                text = {
                                                    Text("Edit")
                                                },
                                                onClick = {

                                                    editingMessage = msg
                                                    editText =
                                                        msg.message.content ?: ""

                                                    showEditDialog = true

                                                    expanded = false

                                                }
                                            )

                                        }

                                        DropdownMenuItem(
                                            text = {

                                                Text(
                                                    if (msg.message.is_pinned)
                                                        "Unpin"
                                                    else
                                                        "Pin"
                                                )

                                            },
                                            onClick = {

                                                viewmodel.pinMessage(
                                                    msg.message.id
                                                )

                                                expanded = false

                                            }
                                        )

                                        if (isMine) {

                                            DropdownMenuItem(
                                                text = {
                                                    Text("Delete")
                                                },
                                                onClick = {

                                                    viewmodel.deleteCMessage(
                                                        msg.message.id
                                                    )

                                                    expanded = false

                                                }
                                            )

                                        }

                                    }

                                }

                            }

                            if (msg.replyMessage != null) {

                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {

                                    Column(
                                        Modifier.padding(6.dp)
                                    ) {

                                        Text(
                                            text =
                                                msg.replySender?.username ?: "",
                                            color = Color(0xFF6264A7),
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text =
                                                when (msg.replyMessage.message_type) {

                                                    "text" ->
                                                        msg.replyMessage.content ?: ""

                                                    "image" ->
                                                        "📷 Image"

                                                    else ->
                                                        "📄 Document"

                                                },
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                    }

                                }

                                Spacer(
                                    Modifier.height(6.dp)
                                )

                            }

                            val fileUrl = BASE_URL + (msg.message.file_url ?: "")

                            if (msg.message.is_deleted) {

                                Text(
                                    text = "This message was deleted",
                                    color = Color.Gray,
                                    fontStyle = FontStyle.Italic
                                )

                            } else {

                                when (msg.message.message_type) {

                                    "text" -> {

                                        Text(
                                            text = msg.message.content ?: "",
                                            color = Color.Black,
                                            fontSize = 16.sp
                                        )

                                    }

                                    "image" -> {

                                        AsyncImage(
                                            model = fileUrl,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))

                                        )

                                    }

                                    "document" -> {

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {

                                                    val intent = Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse(fileUrl)
                                                    )

                                                    context.startActivity(intent)

                                                }
                                        ) {

                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {

                                                Icon(
                                                    imageVector = Icons.Default.Description,
                                                    contentDescription = null,
                                                    tint = Color(0xFF6264A7)
                                                )

                                                Spacer(Modifier.width(10.dp))

                                                Column(
                                                    modifier = Modifier.weight(1f)
                                                ) {

                                                    Text(
                                                        text = fileUrl.substringAfterLast("/"),
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )

                                                    Text(
                                                        text = "Tap to open",
                                                        color = Color.Gray,
                                                        fontSize = 12.sp
                                                    )

                                                }

                                            }

                                        }

                                    }

                                }

                            }

                            Spacer(
                                Modifier.height(6.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                if (msg.message.is_pinned) {

                                    Icon(
                                        Icons.Rounded.PushPin,
                                        null,
                                        tint = Color(0xFF6264A7),
                                        modifier = Modifier.size(14.dp)
                                    )

                                    Spacer(
                                        Modifier.width(4.dp)
                                    )

                                }

                                Text(
                                    text = msg.message.created_at.toChatDateTime(),
                                    color = Color.Gray,
                                    fontSize = 11.sp
                                )

                            }

                        }

                    }

                }

            }

        }

        if (replyMessage != null) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Replying to ${replyMessage!!.user.username}",
                            color = Color(0xFF6264A7),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(2.dp))

                        Text(
                            text = when (replyMessage!!.message.message_type) {

                                "text" ->
                                    replyMessage!!.message.content ?: ""

                                "image" ->
                                    "📷 Image"

                                "document" ->
                                    "📄 ${
                                        BASE_URL.plus(
                                            replyMessage!!.message.file_url ?: ""
                                        ).substringAfterLast("/")
                                    }"

                                else ->
                                    ""
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.DarkGray
                        )

                    }

                    IconButton(
                        onClick = {
                            replyMessage = null
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = Color.Gray
                        )

                    }

                }

            }

        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {

                        imageLauncher.launch("image/*")

                    }
                ) {

                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = Color(0xFF6264A7)
                    )

                }

                IconButton(
                    onClick = {

                        documentLauncher.launch("*/*")

                    }
                ) {

                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = null,
                        tint = Color(0xFF6264A7)
                    )

                }

                OutlinedTextField(

                    value = textMessage,

                    onValueChange = {

                        textMessage = it

                    },

                    modifier = Modifier.weight(1f),

                    placeholder = {

                        Text("Type a message")

                    },

                    maxLines = 5

                )

                Spacer(
                    Modifier.width(8.dp)
                )

                IconButton(

                    onClick = {

                        if (textMessage.isNotBlank()) {

                            viewmodel.sendCText(
                                textMessage,
                                replyMessage?.message?.id
                            )

                            textMessage = ""

                            replyMessage = null

                        }

                    }

                ) {

                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = null,
                        tint = Color(0xFF6264A7)
                    )

                }

            }

        }

    }

}

fun String.toChatDateTime(): String {
    return LocalDateTime.parse(this)
        .format(DateTimeFormatter.ofPattern("dd MMM • hh:mm a"))
}