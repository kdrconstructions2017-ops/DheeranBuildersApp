package com.dheeranbuilders.app

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF172117)
private val Green = Color(0xFF2F6B3A)
private val Gold = Color(0xFFD4A72C)
private val Cream = Color(0xFFF5F1E7)

data class Project(
    val name: String,
    val client: String,
    val location: String,
    val status: String,
    val progress: Int
)

data class LabourEntry(
    val team: String,
    val count: Int,
    val work: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DheeranBuildersTheme { DheeranApp() } }
    }
}

@Composable
fun DheeranBuildersTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            secondary = Gold,
            background = Cream,
            surface = Color.White,
            onPrimary = Color.White,
            onBackground = Forest
        ),
        typography = Typography(
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        ),
        content = content
    )
}

enum class Screen(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    PROJECTS("Projects", Icons.Default.Apartment),
    ESTIMATE("Estimate", Icons.Default.Calculate),
    LABOUR("Labour", Icons.Default.Groups),
    MORE("More", Icons.Default.Menu)
}

@Composable
fun DheeranApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    val projects = remember {
        mutableStateListOf(
            Project("Kallakudi Residence", "Mr. Arun", "Kallakudi", "Brickwork", 62),
            Project("Commercial Building", "Mrs. Priya", "Lalgudi", "RCC Roof", 38),
            Project("Villa Renovation", "Mr. Kumar", "Trichy", "Finishing", 84)
        )
    }
    val labour = remember {
        mutableStateListOf(
            LabourEntry("Masons", 3, "First-floor brickwork"),
            LabourEntry("Women helpers", 4, "Material shifting"),
            LabourEntry("Male helpers", 2, "M-sand and brick shifting")
        )
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Forest) {
                Screen.entries.forEach {
                    NavigationBarItem(
                        selected = screen == it,
                        onClick = { screen = it },
                        icon = { Icon(it.icon, contentDescription = it.label) },
                        label = { Text(it.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            selectedTextColor = Gold,
                            unselectedIconColor = Color.White.copy(alpha = .7f),
                            unselectedTextColor = Color.White.copy(alpha = .7f),
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (screen) {
            Screen.HOME -> HomeScreen(padding, projects, labour) { screen = it }
            Screen.PROJECTS -> ProjectsScreen(padding, projects)
            Screen.ESTIMATE -> EstimateScreen(padding)
            Screen.LABOUR -> LabourScreen(padding, labour)
            Screen.MORE -> MoreScreen(padding)
        }
    }
}

@Composable
fun Header(title: String, subtitle: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Forest)
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color.White.copy(alpha = .75f), fontSize = 13.sp)
        }
    }
}

@Composable
fun HomeScreen(
    padding: PaddingValues,
    projects: List<Project>,
    labour: List<LabourEntry>,
    navigate: (Screen) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Forest)
                    .padding(20.dp)
            ) {
                Text("DHEERAN BUILDERS", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Build with confidence.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Er. S. Revanth Kumar, B.E. Civil", color = Color.White.copy(alpha = .75f), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryBox("Active", projects.size.toString(), Modifier.weight(1f))
                    SummaryBox("Labour", labour.sumOf { it.count }.toString(), Modifier.weight(1f))
                    SummaryBox("Avg.", "${projects.map { it.progress }.average().toInt()}%", Modifier.weight(1f))
                }
            }
        }
        item {
            Text("Site Management", modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 10.dp),
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Forest)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickCard("Projects", Icons.Default.Apartment, Modifier.weight(1f)) { navigate(Screen.PROJECTS) }
                    QuickCard("Estimate", Icons.Default.Calculate, Modifier.weight(1f)) { navigate(Screen.ESTIMATE) }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickCard("Labour", Icons.Default.Groups, Modifier.weight(1f)) { navigate(Screen.LABOUR) }
                    QuickCard("Materials", Icons.Default.Inventory2, Modifier.weight(1f)) { navigate(Screen.MORE) }
                }
            }
        }
        item {
            Text("Current Projects", modifier = Modifier.padding(20.dp, 22.dp, 20.dp, 8.dp),
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Forest)
        }
        items(projects.take(3)) { ProjectCard(it) }
    }
}

@Composable
fun SummaryBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Color.White.copy(alpha = .10f), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Gold, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(label, color = Color.White.copy(alpha = .75f), fontSize = 11.sp)
        }
    }
}

@Composable
fun QuickCard(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(105.dp), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = title, tint = Green, modifier = Modifier.size(30.dp))
            Text(title, color = Forest, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProjectCard(project: Project) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(project.name, fontWeight = FontWeight.Bold, color = Forest)
                    Text("${project.client} • ${project.location}", fontSize = 12.sp, color = Color.Gray)
                }
                Text("${project.progress}%", color = Green, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { project.progress / 100f },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = Green,
                trackColor = Green.copy(alpha = .15f)
            )
            Spacer(Modifier.height(7.dp))
            Text(project.status, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ProjectsScreen(padding: PaddingValues, projects: MutableList<Project>) {
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(padding)) {
        Header("Projects", "Track every Dheeran Builders site")
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 10.dp)) {
            items(projects) { ProjectCard(it) }
        }
        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Add Project")
        }
    }
    if (showDialog) {
        AddProjectDialog(
            onDismiss = { showDialog = false },
            onAdd = {
                projects.add(it)
                showDialog = false
            }
        )
    }
}

@Composable
fun AddProjectDialog(onDismiss: () -> Unit, onAdd: (Project) -> Unit) {
    var name by remember { mutableStateOf("") }
    var client by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Project name") })
                OutlinedTextField(client, { client = it }, label = { Text("Client") })
                OutlinedTextField(location, { location = it }, label = { Text("Location") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onAdd(Project(name, client, location, "Planning", 0)) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun EstimateScreen(padding: PaddingValues) {
    var area by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("2450") }
    val total = (area.toDoubleOrNull() ?: 0.0) * (rate.toDoubleOrNull() ?: 0.0)

    Column(Modifier.fillMaxSize().padding(padding)) {
        Header("Quick Estimate", "Approximate construction cost")
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(
                value = area,
                onValueChange = { area = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Built-up area (sq.ft)") },
                leadingIcon = { Icon(Icons.Default.SquareFoot, null) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = rate,
                onValueChange = { rate = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Rate per sq.ft (₹)") },
                leadingIcon = { Icon(Icons.Default.CurrencyRupee, null) },
                modifier = Modifier.fillMaxWidth()
            )
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp)) {
                    Text("Estimated Project Value", color = Color.White.copy(alpha = .7f))
                    Text("₹ ${"%,.0f".format(total)}", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Indicative estimate only. Final value depends on drawings, soil, specifications and site conditions.",
                        color = Color.White.copy(alpha = .7f), fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun LabourScreen(padding: PaddingValues, labour: MutableList<LabourEntry>) {
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(padding)) {
        Header("Labour", "Today's manpower and work allocation")
        Text(
            "Total workers: ${labour.sumOf { it.count }}",
            modifier = Modifier.padding(18.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        LazyColumn(Modifier.weight(1f)) {
            items(labour) {
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Green.copy(alpha = .12f), shape = RoundedCornerShape(12.dp)) {
                            Text(it.count.toString(), modifier = Modifier.padding(15.dp), color = Green,
                                fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(it.team, fontWeight = FontWeight.Bold)
                            Text(it.work, color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)
        ) { Text("Add Labour Entry") }
    }
    if (showDialog) {
        var team by remember { mutableStateOf("") }
        var count by remember { mutableStateOf("") }
        var work by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Labour Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(team, { team = it }, label = { Text("Team / trade") })
                    OutlinedTextField(count, { count = it.filter(Char::isDigit) }, label = { Text("Count") })
                    OutlinedTextField(work, { work = it }, label = { Text("Assigned work") })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = team.isNotBlank() && count.toIntOrNull() != null,
                    onClick = {
                        labour.add(LabourEntry(team, count.toInt(), work))
                        showDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun MoreScreen(padding: PaddingValues) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(padding)) {
        Header("Dheeran Builders", "Construction management and client contact")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MoreItem(Icons.Default.Inventory2, "Materials", "Track cement, steel, sand, bricks and purchases")
            MoreItem(Icons.Default.People, "Clients", "Store client and project details")
            MoreItem(Icons.Default.Description, "Documents", "Agreements, quotations and approvals")
            MoreItem(Icons.Default.Call, "Call Office", "97895 28489") {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:9789528489")))
            }
            MoreItem(Icons.Default.LocationOn, "Office", "Kallakudi – 621652, Tamil Nadu")
            MoreItem(Icons.Default.Info, "About", "Dheeran Builders • Version 1.0")
        }
    }
}

@Composable
fun MoreItem(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Green, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}
