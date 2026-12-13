package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import vn.moc.orderapi.measure.Timed;
import vn.moc.orderapi.measure.TimedAspect;

// The lifecycle of a bean that has an aspect, in a small context with no database.
// The output uses unaccented text because Maven's console on Windows garbles accented text.
class BeanLifecycleTest {

    // A small dependency to see when it is injected.
    static class PriceList {
        long peachTeaPrice() {
            return 45_000;
        }
    }

    // A demo bean: prints every step of the lifecycle.
    static class DemoBean {

        private final PriceList priceList;

        DemoBean(PriceList priceList) {
            this.priceList = priceList;
            System.out.println("===== 1. constructor, priceList was injected: " + (priceList != null));
        }

        @PostConstruct
        void afterCreate() {
            System.out.println("===== 3. @PostConstruct, this is " + getClass().getSimpleName());
        }

        @Timed
        public String run() {
            return "this inside the method: " + getClass().getSimpleName() + ", price " + priceList.peachTeaPrice();
        }

        @PreDestroy
        void beforeCancel() {
            System.out.println("===== 6. @PreDestroy");
        }
    }

    // A final method with @Timed: a CGLIB proxy cannot override a final method.
    static class CoMethodFinal {

        private final PriceList priceList;

        CoMethodFinal(PriceList priceList) {
            this.priceList = priceList;
        }

        @Timed
        public final long peachTeaPrice() {
            return priceList.peachTeaPrice();
        }
    }

    // Records the bean before and after initialization, like every other BeanPostProcessor (including the one that creates proxies).
    static class LifecycleLog implements BeanPostProcessor {

        @Override
        public Object postProcessBeforeInitialization(Object bean, String beanName) {
            if (beanName.equals("demoBean")) {
                System.out.println("===== 2. before initialization (BeanPostProcessor): " + bean.getClass().getSimpleName());
            }
            return bean;
        }

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) {
            if (beanName.equals("demoBean")) {
                System.out.println("===== 4. after initialization (BeanPostProcessor): " + bean.getClass().getSimpleName());
            }
            return bean;
        }
    }

    @Configuration
    @EnableAspectJAutoProxy
    static class Config {

        @Bean
        static LifecycleLog logLifecycle() {
            return new LifecycleLog();
        }

        @Bean
        TimedAspect timedAspect() {
            return new TimedAspect(500);
        }

        @Bean
        PriceList priceList() {
            return new PriceList();
        }

        @Bean
        DemoBean demoBean(PriceList priceList) {
            return new DemoBean(priceList);
        }

        @Bean
        CoMethodFinal coMethodFinal(PriceList priceList) {
            return new CoMethodFinal(priceList);
        }
    }

    @Test
    void lifecycleAndWhenProxyAppears() {
        new ApplicationContextRunner().withUserConfiguration(Config.class).run(context -> {
            DemoBean bean = context.getBean(DemoBean.class);
            System.out.println("===== 5. the bean received: " + bean.getClass().getSimpleName()
                    + ", is proxy: " + AopUtils.isAopProxy(bean));
            System.out.println("===== 5. calling run(): " + bean.run());

            assertThat(AopUtils.isCglibProxy(bean)).isTrue();
            assertThat(bean.run()).contains("DemoBean,");
        });
    }

    @Test
    void finalMethodRunsOnProxySoFieldIsNull() {
        new ApplicationContextRunner().withUserConfiguration(Config.class).run(context -> {
            CoMethodFinal bean = context.getBean(CoMethodFinal.class);
            System.out.println("===== final: the bean received is " + bean.getClass().getSimpleName());

            assertThatThrownBy(bean::peachTeaPrice)
                    .isInstanceOf(NullPointerException.class)
                    .satisfies(e -> System.out.println("===== final: " + e));
        });
    }
}
