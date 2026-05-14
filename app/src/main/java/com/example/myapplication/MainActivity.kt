package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.util.*

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: HeroViewModel = viewModel()
                val navController = rememberNavController()
                val currentLanguage by viewModel.currentLanguage.collectAsState()
                val earnedBadges by viewModel.badges.collectAsState()
                val isLoading by viewModel.isLoading.collectAsState()

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("Namma-Kathey", fontWeight = FontWeight.ExtraBold, color = Color(0xFF4E342E)) },
                            actions = {
                                if (earnedBadges.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Stars, contentDescription = null, tint = Color(0xFFFFD600))
                                        Text("${earnedBadges.size}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                    }
                                }
                                IconButton(onClick = { viewModel.toggleLanguage() }) {
                                    Icon(Icons.Default.Language, contentDescription = "Toggle Language")
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFFFE082))
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFFFFB300))
                        } else {
                            NavHost(navController = navController, startDestination = "districts") {
                                composable("districts") { DistrictGrid(viewModel, navController, currentLanguage) }
                                composable("hero_list/{districtEn}") { backStack ->
                                    val districtEn = backStack.arguments?.getString("districtEn") ?: ""
                                    HeroList(viewModel, navController, districtEn, currentLanguage)
                                }
                                composable("story/{heroId}") { backStack ->
                                    val heroId = backStack.arguments?.getString("heroId") ?: ""
                                    StoryBook(viewModel, navController, heroId, currentLanguage, tts)
                                }
                                composable("quiz/{heroId}") { backStack ->
                                    val heroId = backStack.arguments?.getString("heroId") ?: ""
                                    HeroQuiz(viewModel, navController, heroId, currentLanguage)
                                }
                                composable("statue/{heroId}") { backStack ->
                                    val heroId = backStack.arguments?.getString("heroId") ?: ""
                                    StatueLocation(viewModel, heroId, currentLanguage)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale("kn", "IN")
    }

    override fun onDestroy() {
        tts?.stop(); tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun HeroIllustration(imageName: String) {
    val resId = when (imageName) {
        "img_warrior" -> R.drawable.img_warrior
        "img_queen" -> R.drawable.img_queen
        "img_poet" -> R.drawable.img_poet
        "img_fort" -> R.drawable.img_fort
        "img_temple" -> R.drawable.img_temple
        "img_pestle" -> R.drawable.img_pestle
        else -> R.drawable.img_placeholder
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        modifier = Modifier.size(220.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(8.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun DistrictGrid(viewModel: HeroViewModel, navController: NavController, lang: AppLanguage) {
    val districts by viewModel.districts.collectAsState()
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF9C4), Color(0xFFF1F8E9))))) {
        Text(
            if (lang == AppLanguage.ENGLISH) "Select District" else "ಜಿಲ್ಲೆಯನ್ನು ಆರಿಸಿ",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp),
            color = Color(0xFF2E7D32)
        )
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f).padding(8.dp)) {
            items(districts.keys.toList()) { districtEn ->
                val hero = districts[districtEn]?.firstOrNull() ?: return@items
                val name = if (lang == AppLanguage.ENGLISH) hero.districtEn else hero.districtKn
                Card(
                    modifier = Modifier.padding(8.dp).height(100.dp).clickable { navController.navigate("hero_list/${Uri.encode(districtEn)}") },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Map, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                            Text(name, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeroList(viewModel: HeroViewModel, navController: NavController, districtEn: String, lang: AppLanguage) {
    val heroes = remember(districtEn) { viewModel.getHeroesForDistrict(districtEn) }
    val earnedBadges by viewModel.badges.collectAsState()
    Column(Modifier.fillMaxSize().background(Color(0xFFE3F2FD))) {
        val districtDisplayName = heroes.firstOrNull()?.let { if (lang == AppLanguage.ENGLISH) it.districtEn else it.districtKn } ?: districtEn
        Text(
            if (lang == AppLanguage.ENGLISH) "Heroes of $districtDisplayName" else "$districtDisplayName ನ ವೀರರು",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp),
            color = Color(0xFF1565C0)
        )
        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(heroes) { hero ->
                val hasBadge = earnedBadges.contains(hero.id)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { navController.navigate("story/${hero.id}") },
                    colors = CardDefaults.cardColors(containerColor = if (hasBadge) Color(0xFFE8F5E9) else Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).background(if (hasBadge) Color(0xFF4CAF50) else Color(0xFFBBDEFB), CircleShape), contentAlignment = Alignment.Center) {
                            if (hasBadge) Icon(Icons.Default.Check, null, tint = Color.White)
                            else Text(if (lang == AppLanguage.ENGLISH) hero.nameEn.take(1) else hero.nameKn.take(1), fontWeight = FontWeight.Bold)
                        }
                        Text(if (lang == AppLanguage.ENGLISH) hero.nameEn else hero.nameKn, modifier = Modifier.weight(1f).padding(start = 16.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (hasBadge) Icon(Icons.Default.Stars, null, tint = Color(0xFFFFD600))
                    }
                }
            }
        }
    }
}

@Composable
fun StoryBook(viewModel: HeroViewModel, navController: NavController, heroId: String, lang: AppLanguage, tts: TextToSpeech?) {
    val allHeroes by viewModel.heroes.collectAsState()
    val hero = remember(allHeroes, heroId) { allHeroes.find { it.id == heroId } } ?: return
    val pagerState = rememberPagerState(pageCount = { hero.stories.size })
    Column(Modifier.fillMaxSize().background(Color(0xFFFFFDE7))) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val story = hero.stories[page]
            val text = if (lang == AppLanguage.ENGLISH) story.textEn else story.textKn
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                HeroIllustration(story.image)
                Spacer(Modifier.height(24.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text, fontSize = 19.sp, textAlign = TextAlign.Center, lineHeight = 28.sp, color = Color(0xFF3E2723))
                        Spacer(Modifier.height(20.dp))
                        Button(onClick = { 
                            tts?.setLanguage(if (lang == AppLanguage.ENGLISH) Locale.US else Locale("kn", "IN"))
                            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null) 
                        }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41))) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (lang == AppLanguage.ENGLISH) "Read Aloud" else "ಓದಿಸು")
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = { navController.navigate("quiz/$heroId") }, Modifier.height(56.dp).weight(1f).padding(end = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))) { Text(if (lang == AppLanguage.ENGLISH) "Hero Quiz" else "ವೀರರ ರಸಪ್ರಶ್ನೆ") }
            Button(onClick = { navController.navigate("statue/$heroId") }, Modifier.height(56.dp).weight(1f).padding(start = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))) { Text(if (lang == AppLanguage.ENGLISH) "Find Statue" else "ವಿಗ್ರಹ") }
        }
    }
}

@Composable
fun HeroQuiz(viewModel: HeroViewModel, navController: NavController, heroId: String, lang: AppLanguage) {
    val allHeroes by viewModel.heroes.collectAsState()
    val hero = remember(allHeroes, heroId) { allHeroes.find { it.id == heroId } } ?: return
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    if (done) {
        val won = score == hero.quiz.size
        LaunchedEffect(Unit) { if (won) viewModel.addBadge(heroId) }
        Column(Modifier.fillMaxSize().background(Color(0xFFFCE4EC)), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Score: $score/${hero.quiz.size}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF880E4F))
            if (won) Text("🏅 Heritage Badge Earned!", fontSize = 24.sp, color = Color(0xFFF57F17), textAlign = TextAlign.Center)
            Button(onClick = { navController.popBackStack() }, Modifier.padding(top = 32.dp)) { Text("Back to Story") }
        }
    } else {
        val q = hero.quiz[index]
        Column(Modifier.fillMaxSize().background(Color(0xFFF3E5F5)).padding(24.dp)) {
            LinearProgressIndicator(progress = { (index + 1).toFloat() / hero.quiz.size }, Modifier.fillMaxWidth().height(12.dp).clip(CircleShape), color = Color(0xFF9C27B0))
            Spacer(Modifier.height(32.dp))
            Text(if (lang == AppLanguage.ENGLISH) q.questionEn else q.questionKn, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
            Spacer(Modifier.weight(1f))
            (if (lang == AppLanguage.ENGLISH) q.optionsEn else q.optionsKn).forEachIndexed { i, opt ->
                Button(onClick = { 
                    if (i == q.correctAnswerIndex) score++
                    if (index < hero.quiz.size - 1) index++ else done = true
                }, Modifier.fillMaxWidth().padding(vertical = 8.dp).height(64.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFBA68C8))) {
                    Text(opt, color = Color(0xFF4A148C), fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun StatueLocation(viewModel: HeroViewModel, heroId: String, lang: AppLanguage) {
    val allHeroes by viewModel.heroes.collectAsState()
    val hero = remember(allHeroes, heroId) { allHeroes.find { it.id == heroId } } ?: return
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Color(0xFFFFEBEE)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Museum, null, Modifier.size(100.dp), tint = Color(0xFFD32F2F))
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = if (lang == AppLanguage.ENGLISH) "Memorial Location:" else "ಸ್ಮಾರಕದ ಸ್ಥಳ:", fontSize = 18.sp, color = Color.Gray)
        Text(hero.statueLocation, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, color = Color(0xFFC62828))
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(hero.statueLocation)}"))) }, Modifier.height(56.dp).fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) {
            Icon(Icons.Default.Directions, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (lang == AppLanguage.ENGLISH) "Open in Google Maps" else "ಮ್ಯಾಪ್‌ನಲ್ಲಿ ನೋಡಿ")
        }
    }
}
