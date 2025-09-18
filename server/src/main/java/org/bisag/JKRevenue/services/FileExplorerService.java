package org.bisag.JKRevenue.services;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bisag.JKRevenue.DTO.FileItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FileExplorerService {

    @Value("${mediaPath}")
    private String mediaPath;

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public List<FileItem> getDirectoryContents(String relativePath) {
        File dir = new File(mediaPath, relativePath);
        if (!dir.exists() || !dir.isDirectory()) {
            return new ArrayList<>();
        }

        File[] files = dir.listFiles();
        List<FileItem> items = new ArrayList<>();

        if (files != null) {
            for (File file : files) {
                FileItem item = new FileItem();
                item.setName(file.getName());
                item.setPath(relativePath + File.separator + file.getName());
                item.setDateModified(sdf.format(new Date(file.lastModified())));
                if (file.isDirectory()) {
                    item.setType("folder");
                    item.setContent(null); // Load content only when requested (drill-down)
                } else {
                    item.setType("file");
                    item.setContent(null);
                }
                items.add(item);
            }
        }

        return items;
    }
}
