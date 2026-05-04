package modular.prosperity.constant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;
import springfox.documentation.service.Contact;

/**
 * @ClassName: SwaggerConfig
 * @Description:
 * @Author: HallwayCheung
 * @Date: 2021/3/31 14:13
 * @Version
 */
@Configuration
@EnableSwagger2WebMvc
// @EnableKnife4j    // 因为在配置文件中配置，因此不需要这个注解了
public class Knife4jConfig {

    @Bean(value = "test")
    public Docket test() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(new ApiInfoBuilder()
                        .title("校园墙小程序接口文档")
                        .description("校园墙小程序接口文档")
                        .version("1.0")
                        .contact(new Contact("HallwayCheung", "http://mail.qq.com", "145xxxxx@qq.com"))
                        .build())
                //分组名称
                .groupName("main")
                .select()
                //这里指定Controller扫描包路径
                .apis(RequestHandlerSelectors.basePackage("modular.prosperity.controller"))
                .paths(PathSelectors.any())
                .build();
    }

}
