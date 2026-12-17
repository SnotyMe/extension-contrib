package me.snoty.contrib.node.ai.prompt

import me.snoty.contrib.node.ai.openai.client.OpenAIConfig
import me.snoty.extension.config.ConfigLoader
import me.snoty.extension.config.load
import org.koin.core.annotation.Single

data class AIPromptConfig(
	val apiUrl: String,
	val apiKey: String,
	val model: String,
) {
	fun toOpenAIConfig() = OpenAIConfig(
		apiUrl = apiUrl,
		model = model,
		apiKey = apiKey,
	)
}

@Single
fun provideAIPromptConfig(configLoader: ConfigLoader): AIPromptConfig =
	configLoader.load(prefix = "ai.prompt")
