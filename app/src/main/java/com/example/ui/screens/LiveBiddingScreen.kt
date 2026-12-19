package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BidMessage
import com.example.model.Committee
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveBiddingScreen(
    committee: Committee,
    bids: List<BidMessage>,
    currentUserId: String,
    isAdmin: Boolean,
    countdownRemainingSeconds: Long,
    onStartLiveBidding: (Long) -> Unit,
    onPlaceBid: (Long) -> Unit,
    onSendChat: (String) -> Unit,
    onEndAndDeclareWinner: () -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val waHeaderGreen = Color(0xFF075E54)
    val waBgColor = Color(0xFFECE5DD)
    val waAdminBubble = Color(0xFFD9FDD3)
    val waSendGreen = Color(0xFF00A884)

    LaunchedEffect(bids.size) {
        if (bids.isNotEmpty()) {
            listState.animateScrollToItem(bids.size - 1)
        }
    }

    val timerText = if (countdownRemainingSeconds > 0L) {
        val mins = countdownRemainingSeconds / 60
        val secs = countdownRemainingSeconds % 60
        String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    } else {
        "लाइव चैट"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = waHeaderGreen,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = committee.name.ifBlank { "BC ग्रुप" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "₹${committee.totalBcAmount} • $timerText",
                            fontSize = 12.sp,
                            color = if (countdownRemainingSeconds > 0L) Color(0xFFFFEB3B) else Color(0xFFD0ECE7),
                            maxLines = 1
                        )
                    }
                },
                actions = {
                    if (isAdmin) {
                        Button(
                            onClick = onEndAndDeclareWinner,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFD54F),
                                contentColor = Color(0xFF111B21)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .padding(end = 4.dp)
                        ) {
                            Text(
                                text = "बंद करें",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(waBgColor)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(bids) { msg ->
                    val isMineOrAdmin = msg.senderUid == currentUserId
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val timeText = msg.createdAt?.toDate()?.let {
                        timeFormat.format(it)
                    } ?: ""
                    val displayText = if (msg.amount > 0L) {
                        "${msg.amount}"
                    } else {
                        msg.message
                    }

                    WhatsAppStyleBubble(
                        senderName = msg.senderName.ifBlank { "Member" },
                        messageText = displayText,
                        timeText = timeText,
                        isRightSide = isMineOrAdmin,
                        adminBubbleColor = waAdminBubble
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "बोली राशि या मैसेज लिखें...",
                                color = Color.Gray,
                                fontSize = 15.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        maxLines = 3
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                FloatingActionButton(
                    onClick = {
                        val trimmed = inputText.trim()
                        if (trimmed.isNotEmpty()) {
                            val amount = trimmed.replace(",", "").toLongOrNull()
                            if (amount != null && amount > 0L) {
                                onPlaceBid(amount)
                            } else {
                                onSendChat(trimmed)
                            }
                            inputText = ""
                        }
                    },
                    containerColor = waSendGreen,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send"
                    )
                }
            }
        }
    }
}

@Composable
private fun WhatsAppStyleBubble(
    senderName: String,
    messageText: String,
    timeText: String,
    isRightSide: Boolean,
    adminBubbleColor: Color
) {
    val alignment = if (isRightSide) Alignment.End else Alignment.Start
    val bubbleColor = if (isRightSide) adminBubbleColor else Color.White
    val shape = if (isRightSide) {
        RoundedCornerShape(topStart = 12.dp, topEnd = 0.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
    } else {
        RoundedCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
    }

    val nameColors = listOf(
        Color(0xFF00796B),
        Color(0xFF1565C0),
        Color(0xFFC62828),
        Color(0xFF6A1B9A),
        Color(0xFFEF6C00)
    )
    val nameColor = nameColors[kotlin.math.abs(senderName.hashCode()) % nameColors.size]

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = shape,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(min = 90.dp, max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                if (!isRightSide) {
                    Text(
                        text = senderName,
                        color = nameColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = messageText,
                    color = Color(0xFF111B21),
                    fontSize = 16.sp,
                    fontWeight = if (isRightSide) FontWeight.Normal else FontWeight.Medium
                )
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (timeText.isNotEmpty()) {
                        Text(
                            text = timeText,
                            fontSize = 10.sp,
                            color = Color(0xFF667781)
                        )
                    }
                    if (isRightSide) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = Color(0xFF53BDEB),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
