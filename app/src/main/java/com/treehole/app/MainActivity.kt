package com.treehole.app
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class Post(val id: String, val text: String, val images: List<String>, val time: Long)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { TreeHoleApp(this) } }
}
private fun loadPosts(c: Context): List<Post> = try {
    val a = JSONArray(c.getSharedPreferences("treehole", 0).getString("posts", "[]"))
    (0 until a.length()).map { i ->
        val o = a.getJSONObject(i); val p = o.getJSONArray("images")
        Post(o.getString("id"), o.optString("text"), (0 until p.length()).map { p.getString(it) }, o.getLong("time"))
    }.sortedByDescending { it.time }
} catch (_: Exception) { emptyList() }
private fun savePosts(c: Context, posts: List<Post>) {
    val a = JSONArray()
    posts.forEach { post ->
        val pics = JSONArray(); post.images.forEach { pics.put(it) }
        a.put(JSONObject().put("id", post.id).put("text", post.text).put("images", pics).put("time", post.time))
    }
    c.getSharedPreferences("treehole", 0).edit().putString("posts", a.toString()).apply()
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TreeHoleApp(context: Context) {
    var posts by remember { mutableStateOf(loadPosts(context)) }
    var draft by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(listOf<String>()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        val paths = uris.take(9 - selected.size).mapNotNull { uri ->
            runCatching {
                val f = File(context.filesDir, "image_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input -> f.outputStream().use { input.copyTo(it) } }
                f.absolutePath
            }.getOrNull()
        }
        selected = (selected + paths).take(9)
    }
    val bg = Color(0xFFF7F3EE)
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF557B68), background = bg, surface = Color.White)) {
        Scaffold(containerColor = bg, topBar = { CenterAlignedTopAppBar(title = { Text("树洞", style = MaterialTheme.typography.headlineSmall) }) }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("把此刻的心情，轻轻放在这里。", color = Color(0xFF557B68), style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(draft, { draft = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp), placeholder = { Text("今天有什么想说的？") }, shape = RoundedCornerShape(14.dp))
                            if (selected.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                selected.forEach { path -> AsyncImage(model = File(path), contentDescription = "已选图片", modifier = Modifier.size(64.dp)) }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { picker.launch("image/*") }, enabled = selected.size < 9) { Text("＋ 添加图片 (${selected.size}/9)") }
                                Button(onClick = {
                                    if (draft.isNotBlank() || selected.isNotEmpty()) {
                                        posts = listOf(Post(UUID.randomUUID().toString(), draft.trim(), selected, System.currentTimeMillis())) + posts
                                        savePosts(context, posts); draft = ""; selected = emptyList()
                                    }
                                }) { Text("存进树洞") }
                            }
                        }
                    }
                }
                item { Text("我的碎碎念 · ${posts.size}", color = Color.Gray, style = MaterialTheme.typography.titleMedium) }
                if (posts.isEmpty()) item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("这里还很安静。", style = MaterialTheme.typography.titleLarge)
                            Text("写下第一条记录，让树洞慢慢装满生活。", color = Color.Gray)
                        }
                    }
                }
                items(posts, key = { it.id }) { post ->
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.getDefault()).format(Date(post.time)), color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                            if (post.text.isNotBlank()) Text(post.text, style = MaterialTheme.typography.bodyLarge)
                            post.images.forEach { path -> AsyncImage(model = File(path), contentDescription = "动态图片", modifier = Modifier.fillMaxWidth().height(180.dp)) }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = {
                                    post.images.forEach { File(it).delete() }
                                    posts = posts.filterNot { it.id == post.id }; savePosts(context, posts)
                                }) { Text("删除", color = Color(0xFF9A7770)) }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
