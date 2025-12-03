package epubedit;
import com.ibm.icu.text.Transliterator;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubReader;
import nl.siegmann.epublib.epub.EpubWriter;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class TransferEpub {

    public static void main(String[] args) throws Exception {

        String inputPath = "input.epub";
        String outputPath = "output_traditional.epub";

        // ⭐ ICU4J: 簡體 → 繁體
        Transliterator s2t = Transliterator.getInstance("Simplified-Traditional");

        // 讀取 EPUB
        EpubReader reader = new EpubReader();
        Book book = reader.readEpub(new File(inputPath).toURI().toURL().openStream());

        List<Resource> contents = book.getContents();

        for (Resource res : contents) {
            if (res.getMediaType().getName().contains("html")) {

                String html = new String(res.getData(), StandardCharsets.UTF_8);

                // 使用 Jsoup 解析
                Document doc = Jsoup.parse(html);

                // 轉換 text nodes
                doc.body().text(s2t.transform(doc.body().text()));

                String updatedHtml = doc.html();

                // 更新資源內容
                res.setData(updatedHtml.getBytes(StandardCharsets.UTF_8));
            }
        }

        // ⭐ 寫回新的 EPUB
        EpubWriter writer = new EpubWriter();
        writer.write(book, new FileOutputStream(new File(outputPath)));

        System.out.println("完成！已輸出：" + outputPath);
    }
}
