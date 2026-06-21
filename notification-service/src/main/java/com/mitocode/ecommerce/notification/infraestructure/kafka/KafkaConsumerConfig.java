package com.mitocode.ecommerce.notification.infraestructure.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.converter.ByteArrayJacksonJsonMessageConverter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Configuración del consumidor Kafka para notification-service.
 *
 * <p><b>Patrón: ByteArrayDeserializer + ByteArrayJacksonJsonMessageConverter</b></p>
 *
 * <p>El deserializador ({@link ByteArrayDeserializer}) lee bytes crudos del topic — sin
 * conocimiento del tipo. El conversor ({@link ByteArrayJacksonJsonMessageConverter}) transforma
 * esos bytes al tipo Java correcto usando Jackson, <em>infiriendo el tipo target desde la
 * firma del método {@code @KafkaListener}</em>.</p>
 *
 * <p>Ventajas frente al antiguo {@code JsonDeserializer} (deprecated desde Spring Kafka 4.0):</p>
 * <ul>
 *   <li>Un único factory para múltiples tipos de evento — no hay que crear un factory por tipo.</li>
 *   <li>El tipo target se determina por reflexión en startup, no por configuración explícita.</li>
 *   <li>El deserializador es genérico: cualquier JSON válido se convierte al tipo del método.</li>
 * </ul>
 */
@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    /**
     * ConsumerFactory que lee bytes crudos del topic.
     * La conversión al tipo Java target se delega al {@link ByteArrayJacksonJsonMessageConverter}.
     */
    @Bean
    public ConsumerFactory<String, byte[]> consumerFactory() {
        Map<String, Object> config = new HashMap<>();

        // Dirección del broker Kafka
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        // Consumer group: todos los pods/instancias del notification-service comparten el mismo
        // group-id → Kafka distribuye las particiones entre ellos (load balancing).
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "notification-group");

        // Leer desde el principio si no hay offset guardado → no perder mensajes en dev.
        // En producción, considerar "latest" para evitar procesar eventos antiguos al arrancar.
        //config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");

        // Deserializadores básicos: String para clave, byte[] para valor.
        // La conversión JSON → Java object la hace el ByteArrayJacksonJsonMessageConverter.
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);

        return new DefaultKafkaConsumerFactory<>(config);
    }

    /**
     * Container factory que convierte automáticamente byte[] al tipo del @KafkaListener.
     *
     * <p>{@link ByteArrayJacksonJsonMessageConverter} inspecciona la firma del método al registrar
     * el listener y usa ese tipo como target de Jackson. No se necesita configuración
     * adicional por tipo — funciona para cualquier clase Java serializable a JSON.</p>
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, byte[]> kafkaListenerContainerFactory(
            ConsumerFactory<String, byte[]> consumerFactory) {

        ConcurrentKafkaListenerContainerFactory<String, byte[]> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        // Conversor: byte[] → tipo del parámetro del @KafkaListener.
        // ByteArrayJacksonJsonMessageConverter reemplaza al deprecado JsonDeserializer (Spring Kafka 4.0).
        factory.setRecordMessageConverter(new ByteArrayJacksonJsonMessageConverter());

        return factory;
    }

    /**
     * KafkaTemplate requerido por {@code @RetryableTopic} para re-publicar mensajes
     * fallidos a los retry topics y al Dead Letter Topic (DLT).
     *
     * <p>Nombre obligatorio: {@code defaultRetryTopicKafkaTemplate} — Spring Kafka 4.0
     * busca exactamente este nombre cuando no hay un único KafkaTemplate en el contexto.
     * El consumidor no produce mensajes de negocio, pero el mecanismo de reintentos
     * sí necesita un productor para mover mensajes entre topics.</p>
     *
     * <p>Usa {@link ByteArraySerializer}: los mensajes se reenvían como bytes crudos,
     * preservando el JSON original sin re-serialización innecesaria.</p>
     */
    @Bean
    public KafkaTemplate<String, byte[]> defaultRetryTopicKafkaTemplate() {
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);

        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));
    }
}
