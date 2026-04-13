![](banner.png)
## Small Logger
A small utility library for logging with support for text formatting.

### Usage Example
```java
import com.umiomikket.logger.Logger;

public static void main(String[] args) {
    // Text styling
    Logger.info("*bold* ~strike~ _underline_");
    
    // Text coloring
    Logger.info("{red:Hello} {b_green:World} {background_purple:!}");
    Logger.info("{255,165,0:Orange text!}");
    Logger.info("{b255,165,0:Orange background text!}");
    Logger.info("{#FF0000:Text with hex red color!}");
    Logger.info("{b#FF0000:Text with hex background red color!}");
    
    // Arguments
    Logger.info("{0} are welcome!", "You");
    
    // Ignore formatting
    Logger.info("\\{0} ignored, \\*ignored*, \\_ignored_, but why?", "You");
}
````
---

### Formatting Without Logging

If you only need to format text without outputting it via the logger, use the `AnsiString` class:\
[view output](example.png)
```java
import com.umiomikket.logger.AnsiString;
import com.umiomikket.logger.AnsiCode;

public static void main(String[] args) {
    try {
        URL url = new URL("link to url image");
        StringBuilder builder = new StringBuilder();
        BufferedImage image = ImageIO.read(url);

        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                Color color = new Color(image.getRGB(x, y));

                builder.append(new AnsiString(
                    "{b{0},{1},{2}:❘❘❘❘❘❘❘}",
                    color.getRed(), color.getGreen(), color.getBlue()
                ));

                /*
                 * Although this is just an example, it is recommended to use AnsiCode,
                 * as it renders images much faster:
                 *
                 * builder.append(
                 *     AnsiCode.background(color.getRed(), color.getGreen(), color.getBlue())
                 *     + “❘❘❘❘❘❘❘”
                 * );
                 */
            }

            builder.append("\n");
        }

        System.out.print(builder);
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

---
### Using Individual Classes

If you need to use the logger or text formatting without including the entire library, you can copy the necessary classes directly into your project:

* [Logger](Logger.java)
* [AnsiString](AnsiString.java)

These classes already contain all necessary internal dependencies.