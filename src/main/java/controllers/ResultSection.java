package controllers;

import java.util.ArrayList;
import java.util.List;

public class ResultSection {
    public final String title;
    public final List<Row> rows;

    public ResultSection(String title, List<Row> rows) {
        this.title = title;
        this.rows = rows == null ? new ArrayList<>() : rows;
    }
}
