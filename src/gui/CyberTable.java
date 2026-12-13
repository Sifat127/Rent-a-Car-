package gui;

import javax.swing.*;
import javax.swing.table.TableModel;

public class CyberTable extends JTable {
    public CyberTable(TableModel model) {
        super(model);
        UITheme.styleTable(this);
    }
}
