package com.gtavi.companion.ui.characters

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gtavi.companion.R
import com.gtavi.companion.core.data.model.Character
import com.gtavi.companion.ui.components.*
import com.gtavi.companion.ui.theme.*

@Composable
fun CharactersScreen(
    onLockedCharacter: () -> Unit,
    viewModel: CharactersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Header
        Text(
            "Charaters",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = OnBackground,
            modifier = Modifier.padding(16.dp)
        )

        if (state.isLoading) {
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                items(4) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .padding(bottom = 16.dp),
                        cornerRadius = 16.dp
                    )
                }
            }
        } else {
            // Prepopulate with hardcoded characters if Firestore is empty
            val displayChars = state.characters.ifEmpty { defaultCharacters }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(displayChars) { character ->
                    CharacterCard(character = character)
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CharacterCard(
    character: Character,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceVariant, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column {
            // Hero Poster Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(SurfaceVariant)
            ) {
                when {
                    character.imageRes != null -> {
                        Image(
                            painter = painterResource(character.imageRes),
                            contentDescription = character.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    character.imageUrl.isNotBlank() -> {
                        AsyncImage(
                            model = character.imageUrl,
                            contentDescription = character.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF1E0A2A), Color(0xFF0F172A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                character.name.firstOrNull()?.toString() ?: "GTA",
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = NeonPink.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // App branding badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ScrimDark)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "GTA VI",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = NeonPink
                    )
                }
            }

            // Character Title & Description
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = OnBackground
                )

                if (character.bio.isNotBlank()) {
                    Text(
                        text = character.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurface.copy(alpha = 0.9f),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

// Hardcoded characters seed list (all free & unlocked)
private val defaultCharacters = listOf(
    Character(
        id = "cal",
        name = "Cal Hampton",
        role = "Jason's Friend",
        bio = "Role: Jason friend\nCal is a conspiracy enthusiast who spends much of his time listening to coast guard communications and browsing the internet. He is laid-back, paranoid, and prefers staying away from the spotlight.",
        faction = "Leonida Keys",
        imageRes = R.drawable.char_cal,
        isPremium = false,
        sortOrder = 0
    ),
    Character(
        id = "boobie",
        name = "Boobie Ike",
        role = "Businessman & Vice City Entrepreneur",
        bio = "A powerful Vice City entrepreneur who built a successful empire through real estate, nightlife, and smart business deals. Wealthy, influential, and always focused on expanding his reach, Boobie Ike is one of the city most respected businessmen.",
        faction = "Vice City",
        imageRes = R.drawable.char_boobie,
        isPremium = false,
        sortOrder = 1
    ),
    Character(
        id = "drequan",
        name = "Dre'Quan Priest",
        role = "Music Producer & Promoter",
        bio = "A talented music producer and promoter who is making a name for himself in Vice Citys music scene. Ambitious and well-connected, Dre'Quan is focused on discovering new talent and turning street success into mainstream fame",
        faction = "Vice City",
        imageRes = R.drawable.char_drequan,
        isPremium = false,
        sortOrder = 2
    ),
    Character(
        id = "baeluxe",
        name = "Bae-Luxe",
        role = "Rapper - Real Dimez",
        bio = "One half of the rap duo Real Dimez, Bae-Luxe is a bold and confident artist known for her sharp lyrics, fearless attitude, and strong social media presence. She is determined to turn her music into lasting success in Vice City.",
        faction = "Music Scene",
        imageRes = R.drawable.char_baeluxe,
        isPremium = false,
        sortOrder = 3
    ),
    Character(
        id = "roxy",
        name = "Roxy",
        role = "Rapper - Real Dimez",
        bio = "The other half of Real Dimez, Roxy is a charismatic rapper known for her bold personality, catchy performances, and unwavering confidence. Together with Bae-Luxe, she determined to dominate Vice City hip-hop scene and build a lasting legacy.",
        faction = "Music Scene",
        imageRes = R.drawable.char_roxy,
        isPremium = false,
        sortOrder = 4
    ),
    Character(
        id = "raul",
        name = "Raul Bautista",
        role = "Heist Mastermind & Mentor",
        bio = "Raul Bautista is a charismatic, seasoned bank robber and criminal crew leader operating within Vice City. He serves as a mentor and orchestrator for protagonists Lucia and Jason, pulling them into high-stakes heists. Known for his calculating ambition, he seamlessly navigates both luxury and the criminal underworld.",
        faction = "Underworld",
        imageRes = R.drawable.char_raul,
        isPremium = false,
        sortOrder = 5
    ),
    Character(
        id = "jason",
        name = "Jason Duval",
        role = "Protagonist",
        bio = "A former military man who found himself drifting into the criminal underworld of the Leonida Keys after leaving service. Jason spent years running product for local dealers, staying small and staying alive, but now he's looking for a way out — and a chance at something better.",
        faction = "Independent",
        imageRes = R.drawable.char_jason,
        isPremium = false,
        sortOrder = 6
    ),
    Character(
        id = "lucia",
        name = "Lucia Caminos",
        role = "Protagonist",
        bio = "Lucia learned to fight early and fight smart. After serving time in Leonida Penitentiary for a crime she committed to protect her family, she's navigating a dangerous path forward — careful, calculating, and determined to build something real on her own terms.",
        faction = "Independent",
        imageRes = R.drawable.char_lucia,
        isPremium = false,
        sortOrder = 7
    ),
    Character(
        id = "brian",
        name = "Brian Heder",
        role = "Smuggler & Boatyard Operator",
        bio = "An old-school smuggler who runs a boatyard operation in the Keys with his wife. Brian keeps things simple and prefers the quiet work, but the changing tides of the Leonida underworld keep pulling him back into complicated situations.",
        faction = "Keys",
        imageRes = R.drawable.char_brian,
        isPremium = false,
        sortOrder = 8
    )
)
