package modular.prosperity.codegenerator;

/**
 * 代码生成器的主启动类。注意: 使用后要更改配置，以防生成的表被覆盖
 *
 * @author qiutian
 */
public class CodeGenerator {

    public static void main(String[] args) {
//        作者信息
        String author = "HallwayCheung";

//        模块名
        String moduleName = "src";

//        表名
        String[] tables = {
                "points"
        };

        new CodeGeneratorConfig(author, moduleName, tables).generate();
    }
}
