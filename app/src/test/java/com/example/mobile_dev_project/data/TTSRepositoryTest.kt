import com.example.mobile_dev_project.data.TtsState
import kotlinx.coroutines.flow.MutableStateFlow

class TTSRepositoryTest {
    val state = MutableStateFlow<TtsState>(TtsState.Idle)
    val rate = MutableStateFlow(1.0f)
    val pitch = MutableStateFlow(1.0f)

    fun play() { state.value = TtsState.Playing }
    fun pause() { state.value = TtsState.Paused }
    fun stop() { state.value = TtsState.Idle }
    fun setRate(v: Float) { rate.value = v }
    fun setPitch(v: Float) { pitch.value = v }
}




