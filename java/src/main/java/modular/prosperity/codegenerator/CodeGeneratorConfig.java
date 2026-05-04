package modular.prosperity.codegenerator;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.IFill;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import com.baomidou.mybatisplus.generator.fill.Column;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static modular.prosperity.constant.config.MybatisConst.*;

/**
 * 代码生成器配置类
 * 每次用完生成工具，应当讲主方法注释掉，
 * 不然有可能会忘记切换直接生成导致覆盖掉
 * @see <a href="https://baomidou.com/pages/981406/">代码生成器配置</a>
 *
 * @author ly
 */
public class CodeGeneratorConfig {

    private final String[] tableNames;

    private final String author;

    /**
     * 模块名，目前有main和base两个模块？咋的，auth不算啊
     */
    private final String moduleName;


    public CodeGeneratorConfig(String author, String moduleName, String... tableNames) {
        this.author = author;
        this.tableNames = tableNames;
        this.moduleName = moduleName;
    }

    public void generate() {

        String url = "jdbc:mysql://localhost:3306/campus_walls";
        String username = "root";
        String password = "your_password";

        FastAutoGenerator.create(url, username, password)
                // 全局配置
                .globalConfig(builder -> {
                    // 设置作者
                    builder.author(author)
                            // 开启 swagger 模式
                            .enableSwagger()
                            // 覆盖已生成文件
                            .fileOverride()
                            // 输出目录
                            .outputDir(System.getProperty("user.dir") + "/" + moduleName + "/main/java")
                            //开启Swagger注解
                            .enableSwagger()
                            // 禁止打开输出目录
                            .disableOpenDir()
                            // 将数据库中的timestamp映射为java.util.Date
                            .dateType(DateType.TIME_PACK);
                })
                // 包配置
                .packageConfig(builder -> {
                    // 设置父包名
                    builder.parent("modular.prosperity")
                            .controller("controller.OtherFunctions")
                            .entity("entity.OtherFunctions")
                            .service("service.OtherFunctions")
                            .serviceImpl("service.impl.OtherFunctions")
                            .mapper("mapper.OtherFunctions")
                            .pathInfo(Collections.singletonMap(OutputFile.mapperXml,
                                    System.getProperty("user.dir") + "/" + moduleName + "/src/main/resources/mapper/prosperity"))
                    ;
                })
                //生成策略配置
                .strategyConfig(builder -> {
                    builder
                            //  生成Controller是RestController
                            .controllerBuilder()
                            .enableRestStyle();
                    // 设置需要生成的表名
                    builder.addInclude(tableNames);
                    //实体类配置策略
                    builder.entityBuilder()
                            .enableLombok()
                            .enableChainModel()
                            .enableTableFieldAnnotation()
                            .addTableFills(getFillList())
                    ;
                    builder
                            // 生成xml文件时生成BaseResultMap
                            .mapperBuilder()
                            .enableMapperAnnotation()
                            .enableBaseResultMap();

                })
//                .templateConfig(builder -> builder
////                        // 如果参数为空，则全部不覆盖
////                        // 如果有参数，则除了有参数的全部覆盖
//                        .disable(
////                                //这里没写实体类，则是只覆盖测试类
////                                //要什么就注释什么
//                                TemplateType.SERVICE,
//                                TemplateType.SERVICEIMPL,
//                                TemplateType.CONTROLLER,
//                                TemplateType.ENTITY,
//                                TemplateType.MAPPER,
//                                //实体类修改后，xml应手动自行更改对应ResultMap
//                                TemplateType.XML
//                        )
//                )
                // 使用Freemarker引擎模板
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }

    /**
     * 得到entity自动填充字段列表
     * @return 字段列表
     */
    private List<IFill> getFillList() {
        ArrayList<IFill> fillList = new ArrayList<>();
        fillList.add(new Column(CREATOR, FieldFill.INSERT));
        fillList.add(new Column(ADD_DATE_TIME_NAMING_THE_LINE_METHOD, FieldFill.INSERT));
        fillList.add(new Column(OPERATOR, FieldFill.UPDATE));
        fillList.add(new Column(OPERATION_DATE_TIME_NAMING_THE_LINE_METHOD, FieldFill.UPDATE));
        return fillList;
    }
}
