package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BcCalculator
import com.example.model.RoundRecord

private val EmeraldDark = Color(0xFF022C22)
private val EmeraldDeep = Color(0xFF064E3B)
private val EmeraldMid = Color(0xFF047857)
private val RoyalGold = Color(0xFFFFD700)
private val RoyalGoldSoft = Color(0xFFFDE68A)

@Composable
fun WinnerBreakdownCard(
    committeeName: String,
    roundNumber: Long,
    totalBcAmount: Long,
    totalMembers: Long,
    winnerName: String,
    winnerMobile: String,
    winningBid: Long,
    netPayableToWinner: Long,
    perMemberInstallment: Long,
    sloganText: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = EmeraldDark),
        border = BorderStroke(2.dp, RoyalGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            // रॉयल गोल्ड क्राउन व एमराल्ड ग्रीन हेडर
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EmeraldDeep, EmeraldDark)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(RoyalGold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👑", fontSize = 28.sp)
                    }

                    Surface(
                        color = RoyalGold,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = EmeraldDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "दौर #$roundNumber विजेता घोषित",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldDark
                            )
                        }
                    }

                    Text(
                        text = if (winnerMobile.isNotBlank()) "$winnerName ($winnerMobile)" else winnerName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = RoyalGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = sloganText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = RoyalGoldSoft,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Text(
                    text = "संपूर्ण बीसी हिसाब (Auto Breakdown)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RoyalGold
                )

                BreakdownRow("कुल BC कमेटी राशि", BcCalculator.formatRupees(totalBcAmount))
                BreakdownRow("बोली राशि (कितने में तोड़ा)", BcCalculator.formatRupees(winningBid))
                BreakdownRow(
                    "विजेता को मिलने वाली राशि",
                    BcCalculator.formatRupees(netPayableToWinner),
                    highlight = true
                )

                HorizontalDivider(color = RoyalGold.copy(alpha = 0.3f))

                Surface(
                    color = EmeraldMid.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "प्रति सदस्य मासिक किस्त",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "($totalMembers सदस्यों में बराबर बँटी)",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalGoldSoft
                            )
                        }
                        Text(
                            text = BcCalculator.formatRupees(perMemberInstallment),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalGold
                        )
                    }
                }

                Button(
                    onClick = {
                        val text = BcCalculator.buildWinnerShareText(
                            committeeName = committeeName,
                            roundNumber = roundNumber,
                            totalBcAmount = totalBcAmount,
                            totalMembers = totalMembers,
                            winnerName = winnerName,
                            winningBid = winningBid,
                            netPayableToWinner = netPayableToWinner,
                            perMemberInstallment = perMemberInstallment,
                            sloganText = sloganText
                        )
                        shareToWhatsApp(context, text)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalGold,
                        contentColor = EmeraldDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("share_winner_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WhatsApp पर पूरा हिसाब व बधाई शेयर करें",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFD1FAE5),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (highlight) RoyalGold else Color.White
        )
    }
}

@Composable
fun WinnerCelebrationDialog(
    committeeName: String,
    record: RoundRecord,
    isAdmin: Boolean,
    onStartNextRound: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldDeep,
                        border = BorderStroke(1.dp, RoyalGold)
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "बंद करें",
                                tint = RoyalGold
                            )
                        }
                    }
                }

                WinnerBreakdownCard(
                    committeeName = committeeName,
                    roundNumber = record.roundNumber,
                    totalBcAmount = record.totalBcAmount,
                    totalMembers = record.totalMembers,
                    winnerName = record.winnerName,
                    winnerMobile = record.winnerMobile,
                    winningBid = record.winningBid,
                    netPayableToWinner = record.netPayableToWinner,
                    perMemberInstallment = record.perMemberInstallment,
                    sloganText = record.sloganText
                )

                if (isAdmin) {
                    TextButton(onClick = onStartNextRound) {
                        Text(
                            text = "अगले दौर (#${record.roundNumber + 1}) की तैयारी करें",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RoyalGold
                        )
                    }
                }
            }
        }
    }
}
