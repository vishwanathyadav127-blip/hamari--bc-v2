package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Committee
import com.example.model.CommitteeMember
import com.example.model.RoundRecord
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MembersAndInstallmentsScreen(
    committee: Committee,
    members: List<CommitteeMember>,
    rounds: List<RoundRecord>,
    isAdmin: Boolean,
    currentUserId: String,
    onAddMember: (name: String, mobile: String) -> Unit,
    onToggleInstallment: (CommitteeMember) -> Unit,
    onDeleteMember: (CommitteeMember) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { Firebase.firestore }

    var showManualAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newMobile by remember { mutableStateOf("") }

    var dueDayOfMonth by remember { mutableStateOf(25) }
    var dailyLateFine by remember { mutableStateOf(200L) }
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            val doc = db.collection("group_settings").document("rules").get().await()
            if (doc.exists()) {
                dueDayOfMonth = (doc.getLong("dueDayOfMonth") ?: 25L).toInt().coerceIn(1, 28)
                dailyLateFine = (doc.getLong("dailyLateFine") ?: 200L).coerceAtLeast(0L)
            }
        } catch (_: Exception) {
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val picked = extractNameAndPhone(context, uri)
            if (picked != null) {
                onAddMember(picked.first, picked.second)
                Toast.makeText(context, "${picked.first} जुड़ गए!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "नंबर नहीं मिला, हाथ से जोड़ें।", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val overdueDays = remember(dueDayOfMonth) {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        if (today > dueDayOfMonth) (today - dueDayOfMonth) else 0
    }
    val currentLateFine = overdueDays * dailyLateFine

    val installmentAmount = if (committee.perMemberInstallment > 0L) {
        committee.perMemberInstallment
    } else {
        committee.totalBcAmount / committee.totalMembers.coerceAtLeast(1L)
    }

    val paidCount = members.count { it.isPaid }
    val pendingCount = (members.size - paidCount).coerceAtLeast(0)
    val yearlyRounds = remember(rounds) { rounds.takeLast(12).reversed() }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    val headerGreen = Color(0xFF075E54)
    val actionGreen = Color(0xFF128C7E)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
            .padding(12.dp)
    ) {
        // ऊपर कुल सदस्य / जमा / बाकी का सार
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = headerGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("कुल सदस्य", color = Color(0xFFD0ECE7), fontSize = 12.sp)
                        Text("${members.size}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("जमा", color = Color(0xFFA5D6A7), fontSize = 12.sp)
                        Text("$paidCount", color = Color(0xFF69F0AE), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("बाकी", color = Color(0xFFFFAB91), fontSize = 12.sp)
                        Text("$pendingCount", color = Color(0xFFFF5252), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "किस्त: ₹$installmentAmount • अंतिम तिथि: $dueDayOfMonth तारीख" +
                            if (currentLateFine > 0L) " • लेट फाइन: ₹$currentLateFine" else "",
                    color = Color(0xFFE0F2F1),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // टैब स्विचर: 0 = सदस्य व किस्त, 1 = 1 साल का लेज़र (12 महीने)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = headerGreen
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("सदस्य व किस्त", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("1 साल का लेज़र", fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 0) {
            if (isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { contactPickerLauncher.launch(null) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = actionGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("फोनबुक से जोड़ें", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { showManualAddDialog = true },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("लिखकर", fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(members) { member ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (member.isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = member.name.take(1).uppercase().ifBlank { "M" },
                                    color = if (member.isPaid) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = "${member.mobile} • ₹$installmentAmount",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                            if (isAdmin) {
                                Button(
                                    onClick = { onToggleInstallment(member) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (member.isPaid) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(if (member.isPaid) "जमा" else "बाकी", fontSize = 12.sp)
                                }
                                IconButton(onClick = { onDeleteMember(member) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Gray)
                                }
                            } else {
                                Text(
                                    text = if (member.isPaid) "✓ जमा" else "बाकी",
                                    color = if (member.isPaid) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (yearlyRounds.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "अभी कोई पिछला राउंड रिकॉर्ड नहीं है।",
                                modifier = Modifier.padding(16.dp),
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    items(yearlyRounds) { round ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "राउंड ${round.roundNumber} • विजेता: ${round.winnerName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = headerGreen
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "बोली राशि: ₹${round.winningBid}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF111B21)
                                )
                                if (round.completedAt > 0L) {
                                    Text(
                                        text = dateFormatter.format(Date(round.completedAt)),
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualAddDialog) {
        AlertDialog(
            onDismissRequest = { showManualAddDialog = false },
            title = { Text("नया सदस्य जोड़ें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("सदस्य का नाम") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newMobile,
                        onValueChange = { newMobile = it },
                        label = { Text("मोबाइल नंबर") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && newMobile.isNotBlank()) {
                            onAddMember(newName.trim(), newMobile.trim())
                            newName = ""
                            newMobile = ""
                            showManualAddDialog = false
                        }
                    }
                ) {
                    Text("जोड़ें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualAddDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

private fun extractNameAndPhone(context: Context, contactUri: Uri): Pair<String, String>? {
    var name = ""
    var phone = ""
    context.contentResolver.query(contactUri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
            val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
            val hasPhoneIdx = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
            if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: ""
            if (idIdx >= 0 && hasPhoneIdx >= 0 && cursor.getInt(hasPhoneIdx) > 0) {
                val id = cursor.getString(idIdx)
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(id),
                    null
                )?.use { phoneCursor ->
                    if (phoneCursor.moveToFirst()) {
                        val numberIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        if (numberIdx >= 0) phone = phoneCursor.getString(numberIdx) ?: ""
                    }
                }
            }
        }
    }
    return if (name.isNotBlank() && phone.isNotBlank()) Pair(name, phone) else null
}
