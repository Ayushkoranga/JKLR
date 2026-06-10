package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileItem {
    private String name;
    private String type;
    private String path;
    private String dateModified;
    private List<FileItem> content;
}
