import org.gradle.api.Project;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.TaskProvider;
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class OpenApiGenerator {

    private static final Map<String, String> CONFIG_OPTIONS = Map.of(
            "useSpringBoot4", "true",
            "useJackson3", "true",
            "useJakartaEe", "true",
            "useJspecify", "true",
            "openApiNullable", "false",
            "annotationLibrary", "none",
            "documentationProvider", "none",
            "generateJsonIncludeAnnotations", "false",
            "generateJsonSetterNullsAnnotations", "false");

    private OpenApiGenerator() {
    }

    public static void registerDto(final Project project) {
        register(project, "Dto", "*.yaml", Map.of("models", "", "apis", "false"), Map.of());
    }

    public static void registerApi(final Project project, final String specPattern) {
        register(project, "Api", specPattern, Map.of("apis", "", "models", "false"),
                Map.of("interfaceOnly", "true", "skipDefaultInterface", "true"));
    }

    private static void register(
            final Project project,
            final String pass,
            final String specPattern,
            final Map<String, String> globalProperties,
            final Map<String, String> extraConfigOptions) {
        final var allSpec = project.fileTree(project.getRootProject().file("openapi"),
                tree -> tree.include(specPattern)).getFiles().stream().sorted().toList();
        final var allTask = new ArrayList<TaskProvider<GenerateTask>>();
        for (final var spec : allSpec) {
            final var domain = spec.getName().replaceFirst("\\.yaml$", "");
            final var taskSuffix = domain.isEmpty() ? ""
                    : domain.substring(0, 1).toUpperCase(Locale.ROOT) + domain.substring(1);
            final var generatedSources = project.getLayout().getBuildDirectory()
                    .dir("generated/openapi/" + pass.toLowerCase(Locale.ROOT) + "/" + domain);
            final var allConfigOption = new LinkedHashMap<>(CONFIG_OPTIONS);
            allConfigOption.putAll(extraConfigOptions);

            project.getExtensions().getByType(SourceSetContainer.class).getByName("main").getJava()
                    .srcDir(generatedSources.map(directory -> directory.dir("src/main/java")));

            final var generateTask = project.getTasks().register("generateOpenapi" + pass + taskSuffix,
                    GenerateTask.class, task -> {
                        task.getGeneratorName().set("spring");
                        task.getLibrary().set("spring-boot");
                        task.getWorkerIsolation().set("process");
                        task.getInputSpec().set(project.getLayout().file(project.provider(() -> spec)));
                        task.getOutputDir().set(generatedSources);
                        task.getCleanupOutput().set(true);
                        task.getModelPackage().set("esy.dto." + domain);
                        if ("Api".equals(pass)) {
                            task.getApiPackage().set("esy.gateway.api." + domain);
                        }
                        task.getGlobalProperties().set(globalProperties);
                        task.getConfigOptions().set(allConfigOption);
                        task.getOpenapiGeneratorIgnoreList().set(List.of(
                                "src/main/java/org/openapitools/**",
                                "src/main/resources/**",
                                "src/test/**",
                                "pom.xml",
                                "README.md"));
                    });
            project.getTasks().named("compileJava").configure(task -> task.dependsOn(generateTask));
            allTask.add(generateTask);
        }

        project.getTasks().register("generateOpenapi" + pass, task -> {
            task.setGroup("openapi tools");
            task.setDescription("Dto".equals(pass)
                    ? "Generates OpenAPI DTO models."
                    : "Generates OpenAPI server API interfaces.");
            task.dependsOn(allTask);
        });
    }
}
