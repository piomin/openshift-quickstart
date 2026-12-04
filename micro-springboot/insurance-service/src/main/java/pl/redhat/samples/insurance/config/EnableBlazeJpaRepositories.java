package pl.redhat.samples.insurance.config;

import com.blazebit.persistence.spring.data.repository.config.BlazeRepositoriesRegistrar;
import com.blazebit.persistence.spring.data.repository.config.BlazeRepositoryConfigExtension;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanNameGenerator;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.query.QueryEnhancerSelector;
import org.springframework.data.repository.config.BootstrapMode;
import org.springframework.data.repository.config.DefaultRepositoryBaseClass;
import org.springframework.data.repository.config.RepositoryConfigurationExtension;
import org.springframework.data.repository.config.RepositoryConfigurationSource;
import org.springframework.data.repository.query.QueryLookupStrategy;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Replacement for Blaze-Persistence {@code @EnableBlazeRepositories}. The original annotation does not declare
 * attributes introduced in Spring Data JPA 4.2 (e.g. {@code validateQueries}), which breaks repository bootstrap.
 * Remove it once Blaze-Persistence supports Spring Data JPA 4.2.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Import({EnableBlazeJpaRepositories.Registrar.class})
public @interface EnableBlazeJpaRepositories {

    String[] value() default {};

    String[] basePackages() default {};

    Class<?>[] basePackageClasses() default {};

    Filter[] includeFilters() default {};

    Filter[] excludeFilters() default {};

    String repositoryImplementationPostfix() default "Impl";

    String namedQueriesLocation() default "";

    QueryLookupStrategy.Key queryLookupStrategy() default QueryLookupStrategy.Key.CREATE_IF_NOT_FOUND;

    Class<?> repositoryFactoryBeanClass() default void.class;

    Class<?> repositoryBaseClass() default DefaultRepositoryBaseClass.class;

    Class<? extends BeanNameGenerator> nameGenerator() default BeanNameGenerator.class;

    String entityManagerFactoryRef() default "entityManagerFactory";

    String transactionManagerRef() default "transactionManager";

    boolean considerNestedRepositories() default false;

    boolean enableDefaultTransactions() default true;

    BootstrapMode bootstrapMode() default BootstrapMode.DEFAULT;

    char escapeCharacter() default '\\';

    Class<? extends QueryEnhancerSelector> queryEnhancerSelector() default QueryEnhancerSelector.DefaultQueryEnhancerSelector.class;

    boolean validateQueries() default true;

    class Registrar extends BlazeRepositoriesRegistrar {

        @Override
        protected Class<? extends java.lang.annotation.Annotation> getAnnotation() {
            return EnableBlazeJpaRepositories.class;
        }

        @Override
        protected RepositoryConfigurationExtension getExtension() {
            return new Extension();
        }
    }

    class Extension extends BlazeRepositoryConfigExtension {

        @Override
        public void postProcess(BeanDefinitionBuilder builder, RepositoryConfigurationSource source) {
            super.postProcess(builder, source);
            // the Blaze-Persistence factory bean does not expose the validateQueries property
            builder.getRawBeanDefinition().getPropertyValues().removePropertyValue("validateQueries");
        }
    }
}
