package rendering;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class AssetManager {

    private final Map<String, BufferedImage> images =
            new HashMap<>();

    public AssetManager() {

        loadImage("white_amazon",
                "/sprites/white_amazon.png");

        loadImage("black_amazon",
                "/sprites/black_amazon.png");

        loadImage("blocked",
                "/sprites/blocked.png");

        loadImage("arrow",
                "/sprites/arrow.png");

        loadImage("light_tile",
                "/textures/light_tile.png");

        loadImage("dark_tile",
                "/textures/dark_tile.png");
    }

    private void loadImage(String name, String path) {

        try (InputStream stream =
                     getClass().getResourceAsStream(path)) {

            if (stream == null) {
                System.out.println(
                        "Optional asset missing: " + path);
                return;
            }

            BufferedImage image = ImageIO.read(stream);

            if (image != null) {
                images.put(name, image);
            }

        } catch (IOException e) {

            System.err.println(
                    "Could not load asset: " + path);
        }
    }

    public BufferedImage getImage(String name) {

        return images.get(name);
    }

    public boolean hasImage(String name) {

        return images.containsKey(name);
    }
}