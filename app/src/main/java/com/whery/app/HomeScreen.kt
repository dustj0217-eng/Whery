package com.whery.app

import android.os.Bundle
import android.view.Surface
import android.widget.Button
import android.widget.Filter
import android.widget.Space
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whery.app.ui.theme.WheryTheme

class HomeScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WheryTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    HomeScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen() {

}

@Composable
fun HomeHeader( //맨위
    onNotificationClick: () -> Unit //알림 버튼누른 후 동작
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Column() {
            Row() {
                Text(
                    text = "어디갔지"
                )
                Spacer(Modifier.width(24.dp))
                Text(
                    text = "교내 분실물"
                )
            }
            Spacer(Modifier.height(35.dp))
            Text(
                text = "찾는 시간을 줄여드릴게요.",
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp
            )
        }
        IconButton(
            onClick = onNotificationClick,
            colors = IconButtonDefaults.filledIconButtonColors(Color.LightGray)
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsNone,
                contentDescription = "알림"
            )
        }

    }
}

@Composable
fun SearchBar(
    onClick: () -> Unit
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    Surface(onClick = onClick, color = Color.LightGray) {
        Row() {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "검색", tint = Color.Gray
            )
            Spacer(Modifier.width(16.dp))
            TextField(
                value = searchText,
                onValueChange = { Text -> searchText = Text },
                placeholder = { Text("물건명, 장소, 특징으로 검색") },
            )
            Spacer(Modifier.width(40.dp))
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "필터", tint = Color.Gray
            )
        }

    }
}

@Composable
fun HomeActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    backgroundColor: Color,
    IconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
){
    Surface(
        onClick = onClick,
        color = backgroundColor,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier

    ){
        Column(modifier = Modifier.padding(16.dp)){
            Surface(
                color = Color.White,
                shape = CircleShape,
                shadowElevation = 1.dp
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Iconcolor,

                    modifier = Modifier
                        .padding(10.dp)
                        .size(19.dp)
                )
            }



        }

    }

}


