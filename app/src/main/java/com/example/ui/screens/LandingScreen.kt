package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun LandingScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onExplorePressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VarnikaPrimaryBg)
    ) {
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // 1. Navigation / Logo Header
            LandingHeader(
                onLoginPressed = onNavigateToLogin,
                onRegisterPressed = onNavigateToRegister
            )

            // 2. Hero Section
            LandingHero(
                onStartPressed = onNavigateToRegister,
                onExplorePressed = onExplorePressed
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 3. Features Section
            LandingFeatures()

            Spacer(modifier = Modifier.height(48.dp))

            // 4. How It Works Section
            LandingHowItWorks()

            Spacer(modifier = Modifier.height(48.dp))

            // 5. Testimonials Section
            LandingTestimonials()

            Spacer(modifier = Modifier.height(64.dp))

            // 6. Final Call to Action
            LandingCtaSection(onActionPressed = onNavigateToRegister)

            Spacer(modifier = Modifier.height(64.dp))

            // 7. Premium Footer
            LandingFooter()
        }
    }
}

@Composable
fun LandingHeader(
    onLoginPressed: () -> Unit,
    onRegisterPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo
        Column {
            Text(
                text = "INTERIOR AI",
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = VarnikaAccentCream.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Varnika",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = VarnikaAccentCream
            )
        }

        // Auth quick links
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onLoginPressed,
                colors = ButtonDefaults.textButtonColors(contentColor = VarnikaTextOffWhite),
                modifier = Modifier.testTag("landing_login_button")
            ) {
                Text("Login", fontSize = 14.sp)
            }

            Button(
                onClick = onRegisterPressed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VarnikaAccentSage,
                    contentColor = VarnikaPrimaryBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("landing_register_button")
            ) {
                Text("Register", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LandingHero(
    onStartPressed: () -> Unit,
    onExplorePressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Bento Card 1: Hero Section
        Card(
            colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_varnika_hero),
                        contentDescription = "Varnika Modern Luxury Space",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gradient Overlays
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                                    startY = 100f
                                )
                            )
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        contentColor = VarnikaAccentCream,
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = VarnikaAccentSage,
                                modifier = Modifier.size(12.dp)
                            )
                            Text("Varnika AI v1.0", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Typography setup
                Text(
                    text = "Transform Your",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    color = VarnikaTextOffWhite,
                    lineHeight = 34.sp
                )
                Text(
                    text = "Space with AI",
                    fontSize = 28.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = VarnikaAccentSage,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Upload a photo of your room to get intelligent design recommendations.",
                    fontSize = 14.sp,
                    color = VarnikaTextMuted,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onStartPressed,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VarnikaAccentSage,
                        contentColor = VarnikaPrimaryBg
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upload_room_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Upload Room", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Bento Grid Bottom Row: 2 column side-by-side tiles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bento Card 2: Explore
            Card(
                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp)
                    .clickable { onExplorePressed() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(VarnikaPrimaryBg, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = null,
                            tint = VarnikaAccentCream,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Explore",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = VarnikaTextOffWhite
                        )
                        Text(
                            text = "DESIGNS",
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = VarnikaAccentCream.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bento Card 3: Curated Shop
            Card(
                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp)
                    .clickable { onStartPressed() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalMall,
                                contentDescription = null,
                                tint = VarnikaAccentSage,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(percent = 50)
                        ) {
                            Text(
                                text = "24 New",
                                fontSize = 9.sp,
                                color = VarnikaTextOffWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Curated",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = VarnikaTextOffWhite
                        )
                        Text(
                            text = "FURNITURE SHOP",
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = VarnikaAccentCream.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LandingFeatures(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Intelligence Meets Interior",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentSage,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Text(
            text = "Modern Designer Features",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentCream,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // Feature cards
        FeatureRow(
            icon = Icons.Default.AutoAwesome,
            title = "Generative Room AI",
            description = "Analyzes geometry, natural light placement, and empty layouts to introduce premium, bespoke spatial balance."
        )

        Spacer(modifier = Modifier.height(16.dp))

        FeatureRow(
            icon = Icons.Default.Palette,
            title = "Luxury Theme Selector",
            description = "Toggle styles such as pure Japanese-Scandinavian (Japandi), Mid-Century wooden walnut warmth, or concrete Brutalism."
        )

        Spacer(modifier = Modifier.height(16.dp))

        FeatureRow(
            icon = Icons.Default.ShoppingCart,
            title = "Curated Interior Shopping",
            description = "Get exact furniture fits complete with estimated pricing and placements tailored directly to your room dimensions."
        )
    }
}

@Composable
fun FeatureRow(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(VarnikaSecondaryBg, RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(VarnikaAccentSage.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VarnikaAccentSage,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = VarnikaTextOffWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 14.sp,
                color = VarnikaTextMuted,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun LandingHowItWorks(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .background(VarnikaSecondaryBg, RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Text(
            text = "Simple Three-Step Alchemy",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentSage,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
        )

        Text(
            text = "How Varnika Works",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentCream,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        // Timeline Items
        HowItWorksStep(stepNumber = "01", title = "Choose or Snap", description = "Take a photo of your existing room or test our system using empty high-fidelity layout presets.")
        HowItWorksDivider()
        HowItWorksStep(stepNumber = "02", title = "Select Design Profile", description = "Set your design direction ranging from sleek concrete lines to warm cream linen fabrics.")
        HowItWorksDivider()
        HowItWorksStep(stepNumber = "03", title = "Reimagine & Shop", description = "Watch as Varnika AI suggests layouts, maps dynamic color schemes, and renders physical catalog cards to tap and explore.")
    }
}

@Composable
fun HowItWorksStep(
    stepNumber: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = stepNumber,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = VarnikaAccentSage,
            style = MaterialTheme.typography.displaySmall
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = VarnikaTextOffWhite,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 14.sp,
                color = VarnikaTextMuted,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun HowItWorksDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(24.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(VarnikaAccentSage, Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun LandingTestimonials(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Critically Acclaimed Spaces",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentSage,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Text(
            text = "User Testimonials",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentCream,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // Testimonial 1
        TestimonialCard(
            quote = "Varnika reimagined our dark living room with its Japandi recommendations. The recommended cream boucle lounge couch fits perfectly in our space!",
            author = "Audrey L.",
            role = "Interior Enthusiast, Denver"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Testimonial 2
        TestimonialCard(
            quote = "As a busy professional, I had no time to select matching textures. Varnika's budget-aligned catalog enabled us to buy curated walnut coffee tables safely under minutes.",
            author = "Devon K.",
            role = "Architect, Singapore"
        )
    }
}

@Composable
fun TestimonialCard(
    quote: String,
    author: String,
    role: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(VarnikaSecondaryBg, RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Icon(
            imageVector = Icons.Default.FormatQuote,
            contentDescription = null,
            tint = VarnikaAccentSage.copy(alpha = 0.4f),
            modifier = Modifier
                .size(36.dp)
                .align(Alignment.Start)
        )

        Text(
            text = "\"$quote\"",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = VarnikaTextOffWhite,
            lineHeight = 22.sp,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Divider(color = VarnikaAccentCream.copy(alpha = 0.1f), modifier = Modifier.padding(bottom = 12.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(text = author, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                Text(text = role, fontSize = 11.sp, color = VarnikaTextMuted)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(5) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = VarnikaGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LandingCtaSection(
    onActionPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .background(
                Brush.radialGradient(
                    colors = listOf(VarnikaSecondaryBg, VarnikaPrimaryBg),
                    center = androidx.compose.ui.geometry.Offset(500f, 200f)
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = VarnikaAccentSage,
                modifier = Modifier
                    .size(40.dp)
                    .padding(bottom = 12.dp)
            )

            Text(
                text = "Elevate Your Space",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = VarnikaAccentCream,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Join Varnika to upload your room photos and get personalized design matches in real-time.",
                fontSize = 14.sp,
                color = VarnikaTextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onActionPressed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VarnikaAccentSage,
                    contentColor = VarnikaPrimaryBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("start_redesign_cta")
            ) {
                Text("Start Reimagining", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LandingFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(VarnikaSecondaryBg.copy(alpha = 0.5f))
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "VARNIKA",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentCream
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Your Room, Reimagined by AI",
            fontSize = 11.sp,
            color = VarnikaAccentSage,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "© 2026 Varnika Luxury Spaces. All Rights Reserved.",
            fontSize = 12.sp,
            color = VarnikaTextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Terms of Service  •  Privacy Policy  •  Enterprise API",
            fontSize = 12.sp,
            color = VarnikaTextMuted.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
    }
}
