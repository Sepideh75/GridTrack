
package com.example.gridtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


import androidx.compose.ui.res.stringResource


// GridTrack's color palette to be creative
private val RacingRed = Color(0xFFE53935)
private val DarkBackground = Color(0xFF0B0D12)
private val CardBackground = Color(0xFF171B25)
private val MutedText = Color(0xFFA7AEBD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = RacingRed,
                    background = DarkBackground,
                    surface = CardBackground
                )
            ) {

                var isLoggedIn by remember {
                    mutableStateOf(false)
                }

                var showSignUp by remember {
                    mutableStateOf(false)
                }

                when {
                    isLoggedIn -> {
                        GridTrackApp()
                    }


                    showSignUp -> {
                        SignUpScreen(
                            onSignUpSuccess = {
                                isLoggedIn = true
                                showSignUp = false
                            },
                            onBack = {
                                showSignUp = false
                            }
                        )
                    }


                    else -> {
                        LoginScreen(
                            onLoginSuccess = {
                                isLoggedIn = true
                            },
                            onSignUpClick = {
                                showSignUp = true
                            }
                        )
                    }
                }
            }
        }

    }
}

@Composable
fun GridTrackApp() {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }


    val tabs = listOf(
        stringResource(R.string.home),
        stringResource(R.string.standings),
        stringResource(R.string.calendar),
        stringResource(R.string.my_driver)
    )


    val symbols = listOf("⌂", "≡", "▦", "★")

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            NavigationBar(
                containerColor = CardBackground
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Text(
                                text = symbols[index],
                                fontSize = 20.sp
                            )
                        },
                        label = { Text(title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RacingRed,
                            selectedTextColor = Color.White,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText,
                            indicatorColor = Color(0xFF3B161A)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GRIDTRACK",
                    color = RacingRed,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "2026",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(
                color = RacingRed.copy(alpha = 0.6f)
            )

            //made in for GridTrackScreen to make it more efficent

            when (selectedTab) {
                0 -> HomeScreen()
                1 -> StandingsScreen()
                2 -> CalendarScreen()
                3 -> MyDriverScreen()
            }

        }
    }
}

@Composable
fun SectionHeading(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun InfoCard(
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                color = RacingRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = subtitle,
                color = Color.White,
                fontSize = 17.sp
            )
        }
    }
}



/*
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GridTrackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GridTrackTheme {
        Greeting("Android")
    }
}

 */