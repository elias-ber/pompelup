package com.example.pompelup.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * viewModelScope utilise le thread principal d'Android, absent dans un test sur PC.
 * Cette règle le remplace avant chaque test, puis le rétablit après.
 *
 * UnconfinedTestDispatcher exécute les coroutines tout de suite :
 * on peut donc vérifier l'état juste après avoir appelé le ViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
