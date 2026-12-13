package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import vn.moc.orderapi.dto.DtoMapper;

// Which beans in order-api are proxies, and what kind of proxy.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ProxyTest {

    @Autowired
    OrderService orderService;

    @Autowired
    EventLogService eventLogService;

    @Autowired
    DtoMapper dtoMapper;

    @Autowired
    OrderRepository orderRepository;

    static String moTa(Object bean) {
        String kind = AopUtils.isCglibProxy(bean) ? "CGLIB proxy (subclass)"
                : AopUtils.isJdkDynamicProxy(bean) ? "JDK proxy (implements the interface)" : "not a proxy";
        return bean.getClass().getName() + " | " + kind
                + " | superclass: " + bean.getClass().getSuperclass().getSimpleName()
                + " | interface: " + Arrays.stream(bean.getClass().getInterfaces()).map(Class::getSimpleName).toList();
    }

    @Test
    void printProxyKindOfBeans() {
        System.out.println("===== orderService:    " + moTa(orderService));
        System.out.println("===== eventLogService: " + moTa(eventLogService));
        System.out.println("===== dtoMapper:       " + moTa(dtoMapper));
        System.out.println("===== orderRepository: " + moTa(orderRepository));

        assertThat(AopUtils.isCglibProxy(orderService)).isTrue();         // has @Transactional and @Timed
        assertThat(AopUtils.getTargetClass(orderService)).isEqualTo(OrderService.class);
        assertThat(AopUtils.isAopProxy(dtoMapper)).isFalse();             // no annotation that needs a proxy
        assertThat(AopUtils.isJdkDynamicProxy(orderRepository)).isTrue(); // the repository is only an interface
    }
}
