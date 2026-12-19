package de.noahtheis13.shaderzen.client.rust;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

final class NativeLibraryLoader {
	private NativeLibraryLoader() {
	}

	static void load() {
		String resource = "/" + libraryResource();
		try (InputStream input = NativeLibraryLoader.class.getResourceAsStream(resource)) {
			if (input == null) {
				throw new UnsatisfiedLinkError("Die Rust-Bibliothek fehlt im Mod-JAR: " + resource);
			}
			Path directory = Files.createTempDirectory("shaderzen-native-");
			Path library = directory.resolve("shaderzen_native.dll");
			Files.copy(input, library);
			directory.toFile().deleteOnExit();
			library.toFile().deleteOnExit();
			System.load(library.toAbsolutePath().toString());
		} catch (IOException exception) {
			UnsatisfiedLinkError error = new UnsatisfiedLinkError(
					"Die Rust-Bibliothek konnte nicht entpackt werden: " + exception.getMessage());
			error.initCause(exception);
			throw error;
		}
	}

	private static String libraryResource() {
		String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
		String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
		if (!os.contains("windows")) {
			throw new UnsatisfiedLinkError("Shader Zen unterstützt aktuell nur Windows x64.");
		}
		if (!arch.equals("amd64") && !arch.equals("x86_64")) {
			throw new UnsatisfiedLinkError("Shader Zen unterstützt auf Windows aktuell nur x64.");
		}
		return "natives/windows-x86_64/shaderzen_native.dll";
	}
}
