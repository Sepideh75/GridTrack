
package com.example.gridtrack

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CancellationException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

private val Red = Color(0xFFE53935)
private val Gray = Color(0xFFA7AEBD)
private val DarkCard = Color(0xFF171B25)

// HOME SCREEN
@Composable
fun HomeScreen() {
    var leader by remember { mutableStateOf<DriverStanding?>(null) }
    var teamLeader by remember { mutableStateOf<ConstructorStanding?>(null) }
    var nextRace by remember { mutableStateOf<F1Race?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }

    val loadError = stringResource(R.string.error_load_season)
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    LaunchedEffect(refresh, loadError) {
        loading = true
        error = ""

        try {
            val drivers = F1Api.service.getDriverStandings().mrData
                .standingsTable.standingsLists.firstOrNull()
                ?.driverStandings.orEmpty()

            leader = drivers.minByOrNull {
                it.position.toIntOrNull() ?: Int.MAX_VALUE
            }

            val teams = F1Api.service.getConstructorStandings().mrData
                .standingsTable.standingsLists.firstOrNull()
                ?.constructorStandings.orEmpty()

            teamLeader = teams.minByOrNull {
                it.position.toIntOrNull() ?: Int.MAX_VALUE
            }

            val today = LocalDate.now()

            nextRace = F1Api.service.getRaceCalendar().mrData
                .raceTable.races
                .filter {
                    runCatching {
                        !LocalDate.parse(it.date).isBefore(today)
                    }.getOrDefault(false)
                }
                .minByOrNull { it.date }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = loadError
        } finally {
            loading = false
        }
    }

    SectionHeading(stringResource(R.string.season_overview))

    Text(
        stringResource(R.string.world_championship),
        color = Red,
        fontSize = 12.sp
    )

    if (loading) {
        CircularProgressIndicator()
    } else if (error.isNotEmpty()) {
        Text(error, color = Color.White)

        Button(onClick = { refresh++ }) {
            Text(stringResource(R.string.retry))
        }
    } else {
        val driver = leader

        InfoCard(
            stringResource(R.string.driver_leader),
            if (driver == null) {
                stringResource(R.string.no_driver_standings)
            } else {
                "${driver.driver.givenName} ${driver.driver.familyName}\n" +
                        "${driver.constructors.firstOrNull()?.name ?: stringResource(R.string.unknown_team)}\n" +
                        stringResource(
                            R.string.points_wins,
                            driver.points,
                            driver.wins
                        )
            }
        )

        val team = teamLeader

        InfoCard(
            stringResource(R.string.constructor_leader),
            if (team == null) {
                stringResource(R.string.no_constructor_standings)
            } else {
                "${team.constructor.name}\n" +
                        stringResource(
                            R.string.points_wins,
                            team.points,
                            team.wins
                        )
            }
        )

        val race = nextRace

        if (race == null) {
            InfoCard(
                stringResource(R.string.calendar_2026),
                stringResource(R.string.no_upcoming_season)
            )
        } else {
            val date = runCatching {
                LocalDate.parse(race.date).format(
                    DateTimeFormatter.ofPattern("MMM d, yyyy", locale)
                )
            }.getOrDefault(race.date)

            InfoCard(
                stringResource(R.string.next_gp),
                "${race.raceName}\n$date\n" +
                        "${race.circuit.circuitName}\n" +
                        "${race.circuit.location.locality}, " +
                        race.circuit.location.country
            )
        }

        OutlinedButton(
            onClick = { refresh++ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(R.string.refresh),
                color = Color.White
            )
        }
    }
}

// STANDINGS SCREEN
@Composable
fun StandingsScreen() {
    var drivers by remember {
        mutableStateOf<List<DriverStanding>>(emptyList())
    }
    var teams by remember {
        mutableStateOf<List<ConstructorStanding>>(emptyList())
    }
    var category by rememberSaveable { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }

    val loadError = stringResource(R.string.error_load_standings)

    LaunchedEffect(retry, loadError) {
        loading = true
        error = ""

        try {
            drivers = F1Api.service.getDriverStandings().mrData
                .standingsTable.standingsLists.firstOrNull()
                ?.driverStandings.orEmpty()

            teams = F1Api.service.getConstructorStandings().mrData
                .standingsTable.standingsLists.firstOrNull()
                ?.constructorStandings.orEmpty()

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = loadError
        } finally {
            loading = false
        }
    }

    SectionHeading(stringResource(R.string.championship_standings))

    Text(
        stringResource(R.string.world_championship),
        color = Red,
        fontSize = 12.sp
    )

    TabRow(
        selectedTabIndex = category,
        containerColor = DarkCard,
        contentColor = Red
    ) {
        Tab(
            selected = category == 0,
            onClick = { category = 0 },
            text = { Text(stringResource(R.string.drivers)) }
        )

        Tab(
            selected = category == 1,
            onClick = { category = 1 },
            text = { Text(stringResource(R.string.constructors)) }
        )
    }

    when {
        loading -> CircularProgressIndicator()

        error.isNotEmpty() -> {
            Text(error, color = Color.White)

            Button(onClick = { retry++ }) {
                Text(stringResource(R.string.retry))
            }
        }

        category == 0 -> {
            if (drivers.isEmpty()) {
                Text(
                    stringResource(R.string.no_driver_standings),
                    color = Color.White
                )
            }

            drivers.forEach { DriverStandingCard(it) }
        }

        else -> {
            if (teams.isEmpty()) {
                Text(
                    stringResource(R.string.no_constructor_standings),
                    color = Color.White
                )
            }

            teams.forEach { ConstructorStandingCard(it) }
        }
    }
}

// DRIVER STANDING CARD

@Composable
fun DriverStandingCard(standing: DriverStanding) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkCard
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "#${standing.position}",
                color = Red,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            DriverPhoto(
                driverId = standing.driver.driverId,
                contentDescription = "${standing.driver.givenName} ${standing.driver.familyName}",
                modifier = Modifier.size(55.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${standing.driver.givenName} ${standing.driver.familyName}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = standing.constructors.firstOrNull()?.name
                        ?: stringResource(R.string.unknown_team),
                    color = Gray,
                    fontSize = 12.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.pts, standing.points),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.wins, standing.wins),
                    color = Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}


// CONSTRUCTOR STANDING CARD
@Composable
fun ConstructorStandingCard(standing: ConstructorStanding) {
    StandingsCard(
        standing.position,
        standing.constructor.name,
        stringResource(R.string.constructor_championship),
        standing.points,
        standing.wins
    )
}

// SHARED STANDINGS CARD
@Composable
private fun StandingsCard(
    position: String,
    name: String,
    subtitle: String,
    points: String,
    wins: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkCard
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "#$position",
                color = Red,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    subtitle,
                    color = Gray,
                    fontSize = 13.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    stringResource(R.string.pts, points),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    stringResource(R.string.wins, wins),
                    color = Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// RACE CALENDAR SCREEN
@Composable
fun CalendarScreen() {
    var races by remember {
        mutableStateOf<List<F1Race>>(emptyList())
    }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }

    val loadError = stringResource(R.string.error_load_calendar)
    val noRaces = stringResource(R.string.no_races)

    LaunchedEffect(retry, loadError, noRaces) {
        loading = true
        error = ""

        try {
            races = F1Api.service.getRaceCalendar().mrData
                .raceTable.races
                .sortedBy { it.round.toIntOrNull() ?: 0 }

            if (races.isEmpty()) {
                error = noRaces
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = loadError
        } finally {
            loading = false
        }
    }

    SectionHeading(stringResource(R.string.race_calendar))

    Text(
        stringResource(R.string.formula_one_season),
        color = Red,
        fontSize = 12.sp
    )

    if (loading) {
        CircularProgressIndicator()
    } else if (error.isNotEmpty()) {
        Text(error, color = Color.White)

        Button(onClick = { retry++ }) {
            Text(stringResource(R.string.retry))
        }
    } else {
        val today = LocalDate.now()

        val next = races.filter {
            runCatching {
                !LocalDate.parse(it.date).isBefore(today)
            }.getOrDefault(false)
        }.minByOrNull { it.date }

        if (next != null) {
            InfoCard(
                stringResource(R.string.upcoming_gp),
                next.raceName
            )
        } else {
            InfoCard(
                stringResource(R.string.season_complete),
                stringResource(R.string.no_upcoming_calendar)
            )
        }

        Text(
            stringResource(R.string.gp_events, races.size),
            color = Gray,
            fontSize = 12.sp
        )

        races.forEach {
            RaceCalendarCard(it, it == next)
        }
    }
}

// INDIVIDUAL RACE CARD
@Composable
fun RaceCalendarCard(race: F1Race, isNext: Boolean) {
    val locale = LocalConfiguration.current.locales[0]
        ?: Locale.getDefault()

    val date = runCatching {
        LocalDate.parse(race.date)
    }.getOrNull()

    val formattedDate = date?.format(
        DateTimeFormatter.ofPattern("MMM d, yyyy", locale)
    ) ?: race.date

    val isPast = date?.isBefore(LocalDate.now()) == true

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNext) {
                Color(0xFF302026)
            } else {
                DarkCard
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.round, race.round),
                    color = Red,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    when {
                        isNext -> stringResource(R.string.next_race)
                        isPast -> stringResource(R.string.completed)
                        else -> stringResource(R.string.upcoming)
                    },
                    color = if (isNext) Red else Gray,
                    fontSize = 12.sp
                )
            }

            Text(
                race.raceName,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                race.circuit.circuitName,
                color = Gray,
                fontSize = 14.sp
            )

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.location_label),
                        color = Gray,
                        fontSize = 10.sp
                    )

                    Text(
                        "${race.circuit.location.locality}, " +
                                race.circuit.location.country,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.race_date),
                        color = Gray,
                        fontSize = 10.sp
                    )

                    Text(
                        formattedDate,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// MY DRIVER SCREEN
@Composable
fun MyDriverScreen() {
    val user = FirebaseAuth.getInstance().currentUser

    if (user == null) {
        Text(
            stringResource(R.string.please_login),
            color = Color.White
        )
        return
    }

    val database = remember(user.uid) {
        FirebaseDatabase.getInstance(
            "https://gridtrack-d9c96-default-rtdb.firebaseio.com"
        )
            .getReference("users")
            .child(user.uid)
            .child("favoriteDriverId")
    }

    var drivers by remember {
        mutableStateOf<List<DriverStanding>>(emptyList())
    }

    var selectedDriver by remember { mutableStateOf("") }
    var favoriteDriver by remember { mutableStateOf("") }
    var suggestedDriver by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }

    val loadError = stringResource(R.string.error_load_drivers)
    val favoriteError = stringResource(R.string.error_load_favorite)
    val saveError = stringResource(R.string.error_save_favorite)
    val saveSuccess = stringResource(R.string.favorite_saved)

    // Load drivers
    LaunchedEffect(retry, loadError) {
        loading = true
        message = ""

        try {
            drivers = F1Api.service.getDriverStandings().mrData
                .standingsTable.standingsLists.firstOrNull()
                ?.driverStandings.orEmpty()

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            message = loadError
        } finally {
            loading = false
        }
    }

    // Load saved favorite
    LaunchedEffect(user.uid, favoriteError) {
        database.get()
            .addOnSuccessListener { snapshot ->
                favoriteDriver =
                    snapshot.getValue(String::class.java) ?: ""
                selectedDriver = favoriteDriver
            }
            .addOnFailureListener {
                message = favoriteError
            }
    }

    SectionHeading(stringResource(R.string.my_driver))

    val favoriteName = drivers.firstOrNull {
        it.driver.driverId == favoriteDriver
    }?.driver?.let {
        "${it.givenName} ${it.familyName}"
    } ?: if (favoriteDriver.isEmpty()) {
        stringResource(R.string.no_favorite)
    } else {
        favoriteDriver
    }


    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkCard
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DriverPhoto(
                driverId = favoriteDriver,
                contentDescription = favoriteName,
                modifier = Modifier.size(90.dp)
            )

            Column {
                Text(
                    stringResource(R.string.favorite_driver),
                    color = Red,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    favoriteName,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }


    Text(
        stringResource(R.string.shake_instruction),
        color = Color.White
    )

    // Accelerometer suggestion
    ShakeToSuggest(drivers) { driver ->
        selectedDriver = driver.driverId
        suggestedDriver =
            "${driver.givenName} ${driver.familyName}"
    }

    if (suggestedDriver.isNotEmpty()) {
        Text(
            stringResource(
                R.string.suggested_driver,
                suggestedDriver
            ),
            color = Red
        )
    }

    Text(
        stringResource(R.string.choose_driver),
        color = Color.White
    )

    if (loading) {
        CircularProgressIndicator()
    } else if (drivers.isEmpty()) {
        Button(onClick = { retry++ }) {
            Text(stringResource(R.string.retry))
        }
    } else {

        drivers.forEach { standing ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RadioButton(
                    selected = selectedDriver ==
                            standing.driver.driverId,
                    onClick = {
                        selectedDriver = standing.driver.driverId
                    }
                )

                DriverPhoto(
                    driverId = standing.driver.driverId,
                    contentDescription =
                        "${standing.driver.givenName} ${standing.driver.familyName}",
                    modifier = Modifier.size(42.dp)
                )

                Text(
                    "${standing.driver.givenName} " +
                            standing.driver.familyName,
                    color = Color.White
                )
            }
        }


        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedDriver.isNotEmpty() && !saving,
            onClick = {
                saving = true
                message = ""

                database.setValue(selectedDriver)
                    .addOnSuccessListener {
                        favoriteDriver = selectedDriver
                        message = saveSuccess
                        saving = false
                    }
                    .addOnFailureListener {
                        message = saveError
                        saving = false
                    }
            }
        ) {
            Text(
                if (saving) {
                    stringResource(R.string.saving)
                } else {
                    stringResource(R.string.save_favorite)
                }
            )
        }
    }

    if (message.isNotEmpty()) {
        Text(message, color = Color.White)
    }
}

// ACCELEROMETER
@Composable
fun ShakeToSuggest(
    drivers: List<DriverStanding>,
    onSuggest: (F1Driver) -> Unit
) {
    val context = LocalContext.current

    val manager = remember {
        context.getSystemService(Context.SENSOR_SERVICE)
                as SensorManager
    }

    val accelerometer = remember {
        manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    val currentOnSuggest by rememberUpdatedState(onSuggest)

    DisposableEffect(drivers, accelerometer) {
        var lastShake = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val movement = x * x + y * y + z * z
                val now = System.currentTimeMillis()

                if (
                    movement > 324f &&
                    now - lastShake > 1500 &&
                    drivers.isNotEmpty()
                ) {
                    lastShake = now
                    currentOnSuggest(drivers.random().driver)
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
            }
        }

        if (accelerometer != null && drivers.isNotEmpty()) {
            manager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        onDispose {
            manager.unregisterListener(listener)
        }
    }

    if (accelerometer == null) {
        Text(
            stringResource(R.string.no_accelerometer),
            color = Color.White
        )
    }

    Button(
        enabled = drivers.isNotEmpty(),
        onClick = {
            currentOnSuggest(drivers.random().driver)
        }
    ) {
        Text(stringResource(R.string.suggest_driver))
    }
}

fun getDriverImageRes(driverId: String): Int {
    return when (driverId.lowercase()) {
        "max_verstappen", "verstappen" -> R.drawable.max_verstappen
        "norris", "lando_norris" -> R.drawable.norris
        "leclerc", "charles_leclerc" -> R.drawable.leclerc
        "piastri", "oscar_piastri" -> R.drawable.piastri
        "russell", "george_russell" -> R.drawable.russell
        "hamilton", "lewis_hamilton" -> R.drawable.hamilton
        "sainz", "carlos_sainz" -> R.drawable.sainz
        "alonso", "fernando_alonso" -> R.drawable.alonso
        "stroll", "lance_stroll" -> R.drawable.stroll
        "gasly", "pierre_gasly" -> R.drawable.gasly
        "ocon", "esteban_ocon" -> R.drawable.ocon
        "hulkenberg", "nico_hulkenberg" -> R.drawable.hulkenberg
        "tsunoda", "yuki_tsunoda" -> R.drawable.tsunoda
        "albon", "alex_albon" -> R.drawable.albon
        "antonelli", "kimi_antonelli" -> R.drawable.antonelli
        "bearman", "oliver_bearman" -> R.drawable.bearman
        "lawson", "liam_lawson" -> R.drawable.lawson
        "hadjar", "isack_hadjar" -> R.drawable.hadjar
        "bortoleto", "gabriel_bortoleto" -> R.drawable.bortoleto
        "lindblad", "arvid_lindblad" -> R.drawable.lindblad
        "colapinto", "franco_colapinto" -> R.drawable.colapinto
        "bottas", "valtteri_bottas" -> R.drawable.bottas
        "perez", "sergio_perez" -> R.drawable.perez
        "hirakawa", "ryo_hirakawa" -> R.drawable.hirakawa
        "camara", "rafael_camara" -> R.drawable.camara
        else -> android.R.drawable.ic_menu_gallery
    }
}

@Composable
fun DriverPhoto(
    driverId: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(
            id = getDriverImageRes(driverId)
        ),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Crop
    )
}
