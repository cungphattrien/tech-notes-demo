package vn.moc.email;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Hàng đợi việc gửi email, và hàng đợi "thư chết" (dead letter) nhận các tin xử lý thất bại hết số lần thử. */
@Configuration
class CauHinhHangDoi {

    static final String HANG_DOI = "email.gui";
    static final String HANG_DOI_CHET = "email.gui.chet";

    @Bean
    DirectExchange sanGui() {
        return new DirectExchange("email");
    }

    @Bean
    DirectExchange sanChet() {
        return new DirectExchange("email.chet");
    }

    @Bean
    Queue hangDoiGui() {
        return QueueBuilder.durable(HANG_DOI)
                .deadLetterExchange("email.chet")          // tin bị từ chối sẽ được chuyển sang đây
                .deadLetterRoutingKey(HANG_DOI_CHET)
                .build();
    }

    @Bean
    Queue hangDoiChet() {
        return QueueBuilder.durable(HANG_DOI_CHET).build();
    }

    @Bean
    Binding noiGui() {
        return BindingBuilder.bind(hangDoiGui()).to(sanGui()).with(HANG_DOI);
    }

    @Bean
    Binding noiChet() {
        return BindingBuilder.bind(hangDoiChet()).to(sanChet()).with(HANG_DOI_CHET);
    }
}
