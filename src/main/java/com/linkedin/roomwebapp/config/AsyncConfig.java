package com.linkedin.roomwebapp.config;

import com.linkedin.roomwebapp.async.RoomCleanerListener;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AsyncConfig {
    private static final String QUEUE_NAME = "room-cleaner";
    private static final String EXCHANGE_NAME = "operations";

    @Bean
    public Queue queue(){
        return new Queue(QUEUE_NAME, false);
    }

    @Bean
    public TopicExchange exchange(){
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding binding(Queue queue, TopicExchange exchange){
        return BindingBuilder.bind(queue).to(exchange).with("landon.room.cleaner");
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(RoomCleanerListener listener){
        return new MessageListenerAdapter(listener, "receiveMessage");//we are telling the adapter to
        // use the receiveMessage method of the RoomCleanerListener to process incoming messages
    }

    @Bean
    public SimpleMessageListenerContainer container(ConnectionFactory connectionFactory,
                                                    MessageListenerAdapter listenerAdapter){
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();//this will create a new message listener container
        container.setConnectionFactory(connectionFactory);//this will set up the connection to the RabbitMQ server
        container.setQueueNames(QUEUE_NAME);//this will specify which queue to listen to
        container.setMessageListener(listenerAdapter);//this will set the message listener to the adapter we created earlier
        container.setAcknowledgeMode(AcknowledgeMode.AUTO);//automatically acknowledge messages after successful processing
        container.setDefaultRequeueRejected(false);//do not requeue messages that fail processing
        container.setConcurrentConsumers(1);//set number of concurrent consumers to 1 to process one message at a time
        container.setMaxConcurrentConsumers(1);//maximum concurrent consumers set to 1
        return container;
    }
}
