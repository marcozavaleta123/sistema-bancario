package com.pe.products.infraestructure.adapter.out.events.kafka.config;

import java.time.Duration;
import java.util.Properties;
import java.util.UUID;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;

@Configuration
public class WalletPaymentKafkaReplyConfiguration {

	@Bean
	@Primary
	KafkaTemplate<Long, String> walletEventKafkaTemplate(
			ProducerFactory<Long, String> producerFactory,
			@Value("${spring.kafka.template.default-topic}") String defaultTopic) {
		KafkaTemplate<Long, String> template = new KafkaTemplate<>(producerFactory);
		template.setDefaultTopic(defaultTopic);
		return template;
	}

	@Bean
	ConcurrentKafkaListenerContainerFactory<Object, Object> kafkaListenerContainerFactory(
			ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
			ConsumerFactory<Object, Object> consumerFactory,
			KafkaTemplate<Long, String> walletEventKafkaTemplate) {
		ConcurrentKafkaListenerContainerFactory<Object, Object> factory =
				new ConcurrentKafkaListenerContainerFactory<>();
		configurer.configure(factory, consumerFactory);
		factory.setReplyTemplate(walletEventKafkaTemplate);
		return factory;
	}

	@Bean
	ConcurrentKafkaListenerContainerFactory<Long, String> walletPaymentReplyContainerFactory(
			ConsumerFactory<Object, Object> consumerFactory) {
		ConcurrentKafkaListenerContainerFactory<Long, String> factory =
				new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(consumerFactory);
		return factory;
	}

	@Bean
	ConcurrentMessageListenerContainer<Long, String> walletPaymentReplyContainer(
			@Qualifier("walletPaymentReplyContainerFactory")
			ConcurrentKafkaListenerContainerFactory<Long, String> containerFactory,
			@Value("${app.kafka.topics.wallet-response}") String replyTopic,
			@Value("${spring.kafka.listener.auto-startup:true}") boolean autoStartup) {
		ConcurrentMessageListenerContainer<Long, String> container = containerFactory.createContainer(replyTopic);
		container.getContainerProperties().setGroupId("wallet-replies-" + UUID.randomUUID());
		Properties consumerProperties = new Properties();
		consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
		container.getContainerProperties().setKafkaConsumerProperties(consumerProperties);
		container.setAutoStartup(autoStartup);
		return container;
	}

	@Bean
	ReplyingKafkaTemplate<Long, String, String> walletPaymentReplyingKafkaTemplate(
			ProducerFactory<Long, String> producerFactory,
			ConcurrentMessageListenerContainer<Long, String> walletPaymentReplyContainer,
			@Value("${spring.kafka.listener.auto-startup:true}") boolean autoStartup) {
		ReplyingKafkaTemplate<Long, String, String> template =
				new ReplyingKafkaTemplate<>(producerFactory, walletPaymentReplyContainer);
		template.setSharedReplyTopic(true);
		template.setAutoStartup(autoStartup);
		return template;
	}

	@Bean
	NewTopic walletPaymentReplyTopic(
			@Value("${app.kafka.topics.wallet-response}") String replyTopic) {
		return TopicBuilder.name(replyTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}

	@Bean
	ApplicationRunner waitForWalletPaymentReplyContainer(
			ReplyingKafkaTemplate<Long, String, String> template,
			@Value("${spring.kafka.listener.auto-startup:true}") boolean autoStartup,
			@Value("${app.kafka.request-reply.assignment-timeout:15s}") Duration assignmentTimeout) {
		return args -> {
			if (autoStartup && !template.waitForAssignment(assignmentTimeout)) {
				throw new IllegalStateException("Kafka reply container did not receive a partition assignment");
			}
		};
	}
}
