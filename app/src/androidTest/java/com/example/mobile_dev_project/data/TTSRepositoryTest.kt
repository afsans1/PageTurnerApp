import com.example.mobile_dev_project.data.TtsState
import kotlinx.coroutines.flow.MutableStateFlow

// Fake repository used for unit testing TtsViewModel
// Allows tests to control and observe state without using Android TTS engine
class TTSRepositoryTest {
    // Test versions of the flows the ViewModel normally reads from
    val state = MutableStateFlow<TtsState>(TtsState.Idle)
    val rate = MutableStateFlow(1.0f)
    val pitch = MutableStateFlow(1.0f)

    // Simulated behavior for play/pause/stop
    fun play() { state.value = TtsState.Playing }
    fun pause() { state.value = TtsState.Paused }
    fun stop() { state.value = TtsState.Idle }
}




