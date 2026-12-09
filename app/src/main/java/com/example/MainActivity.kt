package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GroupLinkRepository
import com.example.data.local.GroupLinksDatabase
import com.example.ui.GroupLinksScreen
import com.example.ui.GroupLinksViewModel
import com.example.ui.theme.GroupLinksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = GroupLinksDatabase.getInstance(applicationContext)
        val repository = GroupLinkRepository(database.groupLinkDao())

        setContent {
            GroupLinksTheme {
                val viewModel: GroupLinksViewModel = viewModel(
                    factory = GroupLinksViewModel.provideFactory(repository),
                )
                GroupLinksScreen(viewModel = viewModel)
            }
        }
    }
}
