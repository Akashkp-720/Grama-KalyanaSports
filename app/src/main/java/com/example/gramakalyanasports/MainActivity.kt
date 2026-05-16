package com.example.gramakalyanasports

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.delay

data class MatchData(
    val team1: String = "",
    val team2: String = ""
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SportsApp()
        }
    }
}

@Composable
fun SportsApp() {

    val navController = rememberNavController()

    Scaffold(

        bottomBar = {

            NavigationBar(
                containerColor = Color(0xFF111827)
            ) {

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("home")
                    },
                    icon = {
                        Icon(Icons.Default.Home, contentDescription = null)
                    },
                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("matches")
                    },
                    icon = {
                        Icon(Icons.Default.SportsCricket, contentDescription = null)
                    },
                    label = {
                        Text("Matches")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("teams")
                    },
                    icon = {
                        Icon(Icons.Default.Groups, contentDescription = null)
                    },
                    label = {
                        Text("Teams")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("history")
                    },
                    icon = {
                        Icon(Icons.Default.List, contentDescription = null)
                    },
                    label = {
                        Text("History")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("profile")
                    },
                    icon = {
                        Icon(Icons.Default.Person, contentDescription = null)
                    },
                    label = {
                        Text("Profile")
                    }
                )
            }
        }

    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(paddingValues)
        ) {

            composable("login") {
                LoginScreen(navController)
            }

            composable("home") {
                HomeScreen()
            }

            composable("matches") {
                MatchesScreen()
            }

            composable("teams") {
                TeamsScreen()
            }

            composable("history") {
                HistoryScreen()
            }

            composable("profile") {
                ProfileScreen(navController)
            }
        }
    }
}

@Composable
fun LoginScreen(navController: NavHostController) {

    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "🏆 Grama-Kalyana Sports",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = email.value,
            onValueChange = {
                email.value = it
            },
            label = {
                Text("Email")
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = password.value,
            onValueChange = {
                password.value = it
            },
            label = {
                Text("Password")
            }
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {

                auth.signInWithEmailAndPassword(
                    email.value,
                    password.value
                ).addOnCompleteListener {

                    if (it.isSuccessful) {

                        navController.navigate("home")
                    }
                }
            }
        ) {

            Text("Login")
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {

                auth.createUserWithEmailAndPassword(
                    email.value,
                    password.value
                ).addOnCompleteListener {

                    if (it.isSuccessful) {

                        navController.navigate("home")
                    }
                }
            }
        ) {

            Text("Register")
        }
    }
}

@Composable
fun HomeScreen() {

    val team1Score = remember { mutableStateOf(0) }
    val team2Score = remember { mutableStateOf(0) }
    val seconds = remember { mutableStateOf(0) }

    val database = FirebaseDatabase.getInstance()
    val scoresRef = database.getReference("live_scores")

    LaunchedEffect(Unit) {

        scoresRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val t1 = snapshot.child("team1")
                    .getValue(Int::class.java)

                val t2 = snapshot.child("team2")
                    .getValue(Int::class.java)

                if (t1 != null) {
                    team1Score.value = t1
                }

                if (t2 != null) {
                    team2Score.value = t2
                }
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })

        while (true) {

            delay(1000)
            seconds.value++
        }
    }

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A),
            Color(0xFF1E293B)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(20.dp)
    ) {

        Text(
            text = "🏆 Grama-Kalyana Sports",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp),

            shape = RoundedCornerShape(30.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E293B)
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),

                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "LIVE MATCH",
                    color = Color.Green,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Match Time: ${seconds.value} sec",
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "🐯 TIGERS VS ⚔️ WARRIORS",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "${team1Score.value} - ${team2Score.value}",
                    color = Color(0xFFF97316),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(25.dp))

                Row {

                    Button(
                        onClick = {

                            team1Score.value++

                            scoresRef.child("team1")
                                .setValue(team1Score.value)
                        }
                    ) {
                        Text("Tigers +")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {

                            team2Score.value++

                            scoresRef.child("team2")
                                .setValue(team2Score.value)
                        }
                    ) {
                        Text("Warriors +")
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                Button(
                    onClick = {

                        team1Score.value = 0
                        team2Score.value = 0
                        seconds.value = 0

                        scoresRef.child("team1").setValue(0)
                        scoresRef.child("team2").setValue(0)
                    }
                ) {

                    Text("Reset Match")
                }

                Spacer(modifier = Modifier.height(25.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    StatsCard(
                        title = "Matches",
                        value = "12",
                        color = Color.Green
                    )

                    StatsCard(
                        title = "Teams",
                        value = "8",
                        color = Color(0xFFF97316)
                    )
                }
            }
        }
    }
}

@Composable
fun StatsCard(
    title: String,
    value: String,
    color: Color
) {

    Card(
        modifier = Modifier.size(120.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A)
        )
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = value,
                color = color,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                color = Color.White
            )
        }
    }
}

@Composable
fun MatchesScreen() {

    val team1 = remember { mutableStateOf("") }
    val team2 = remember { mutableStateOf("") }

    val database = FirebaseDatabase.getInstance()
    val matchesRef = database.getReference("matches")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "🏏 Create Match",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = team1.value,
            onValueChange = {
                team1.value = it
            },
            label = {
                Text("Enter Team 1")
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = team2.value,
            onValueChange = {
                team2.value = it
            },
            label = {
                Text("Enter Team 2")
            }
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {

                val matchId = matchesRef.push().key

                val matchData = mapOf(
                    "team1" to team1.value,
                    "team2" to team2.value
                )

                if (matchId != null) {

                    matchesRef.child(matchId)
                        .setValue(matchData)
                }

                team1.value = ""
                team2.value = ""
            }
        ) {

            Text("Create Match")
        }
    }
}

@Composable
fun TeamsScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "👥 Teams",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        TeamCard("🐯 Tigers", "Rahul Kumar")

        Spacer(modifier = Modifier.height(20.dp))

        TeamCard("⚔️ Warriors", "Arjun Das")
    }
}

@Composable
fun TeamCard(
    team: String,
    captain: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E293B)
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = team,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Captain: $captain",
                color = Color.LightGray
            )
        }
    }
}

@Composable
fun HistoryScreen() {

    val database = FirebaseDatabase.getInstance()
    val matchesRef = database.getReference("matches")

    val matchesList: SnapshotStateList<MatchData> =
        remember {
            mutableStateListOf()
        }

    LaunchedEffect(Unit) {

        matchesRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                matchesList.clear()

                for (matchSnapshot in snapshot.children) {

                    val match =
                        matchSnapshot.getValue(MatchData::class.java)

                    if (match != null) {
                        matchesList.add(match)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "📜 Match History",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {

            items(matchesList) { match ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E293B)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = "${match.team1} VS ${match.team2}",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Tournament Match",
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(navController: NavHostController) {

    val auth = FirebaseAuth.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "👤 Admin Profile",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E293B)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Name: Akash",
                    color = Color.White,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Role: Tournament Admin",
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "App: Grama-Kalyana Sports",
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {

                        auth.signOut()

                        navController.navigate("login")
                    }
                ) {

                    Text("Logout")
                }
            }
        }
    }
}