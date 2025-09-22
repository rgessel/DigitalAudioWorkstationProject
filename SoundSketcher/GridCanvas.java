package assign11;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import javax.swing.JPanel;

/**
 * A grid of rectangles that can be clicked and dragged to draw cells. Creating
 * or removing a cell results in some task being performed. That task must be
 * specified by the subclass.
 * 
 * @author Eric Heisler and Ryan Gessel
 * @version Nov 13, 2024
 */
public abstract class GridCanvas extends JPanel implements MouseListener, MouseMotionListener {

	// Grid information
	private int width, height;
	private int columns, rows;
	private int columnMajorTickSpacing, rowMajorTickSpacing;
	private int rowRestriction, colRestriction;

	private BetterDynamicArray<Cell> cells;

	private Color cellColor;

	private boolean drawing;
	private int currentRow, currentColumn, currentWidth, currentHeight;

	/**
	 * Construct a grid with a given configuration.
	 * 
	 * @param width            - of grid in pixels
	 * @param height           - of grid in pixels
	 * @param rows             - number of rows
	 * @param columns          - number of columns
	 * @param rowMajorTicks    - where darker lines will be drawn
	 * @param columnMajorTicks - where darker lines will be drawn
	 */
	public GridCanvas(int width, int height, int rows, int columns, int rowMajorTickSpacing,
			int columnMajorTickSpacing) {
		this.width = width;
		this.height = height;
		this.rows = rows;
		this.columns = columns;
		this.rowMajorTickSpacing = rowMajorTickSpacing;
		this.columnMajorTickSpacing = columnMajorTickSpacing;

		cellColor = (Color.RED);
		drawing = false;
		currentRow = -1;
		currentColumn = -1;
		currentWidth = -1;
		currentHeight = -1;
		rowRestriction = -1;
		colRestriction = -1;
		cells = new BetterDynamicArray<Cell>();

		this.setPreferredSize(new Dimension(width, height));
		this.setBackground(new Color(244, 237, 221));

		this.addMouseListener(this);
		this.addMouseMotionListener(this);
	}

	/**
	 * Set the number of columns in the grid. Then repaint the component. If the
	 * number is < 1, set to 1.
	 * 
	 * @param columns - new number of columns
	 */
	public void setColumns(int newColumns) {
		if (newColumns < 1) {
			this.columns = 1;
		} else {
			this.columns = newColumns;
		}

		repaint();
	}

	/**
	 * Set the number of rows in the grid. Then repaint the component. If the number
	 * is < 1, set to 1.
	 * 
	 * @param rows - new number of rows
	 */
	public void setRows(int newRows) {
		if (newRows < 1) {
			this.rows = 1;
		} else {
			this.rows = newRows;
		}

		repaint();
	}
	
	/**
	 * Getter method for the number of rows.
	 * 
	 * @return The number of rows.
	 */
	public int getRows() {
		return rows;
	}

	/**
	 * Set restrictions for the width or height of cells. Setting to a non-positive
	 * number means that dimension is not restricted.
	 * 
	 * @param rowRestriction - height of cells or unrestricted if not positive
	 * @param colRestriction - width of cells or unrestricted if not positive
	 */
	public void setRestrictions(int rowRestriction, int colRestriction) {
		if (rowRestriction < 0) {
			this.rowRestriction = -1;
		} else {
			this.rowRestriction = rowRestriction;
		}

		if (colRestriction < 0) {
			this.colRestriction = -1;
		} else {
			this.colRestriction = colRestriction;
		}
	}

	/**
	 * Adds a cell to the collection with the given position and size. Then repaints
	 * the component. This is where colors can be set.
	 * 
	 * @param row    - vertical position of cell
	 * @param column - horizontal position of cell
	 * @param width  - of cell
	 * @param height - of cell
	 */
	public void addCell(int row, int column, int height, int width) {
		Cell cell = new Cell(row, column, height, width, cellColor);
		this.cells.add(cell);
		repaint();
	}

	/**
	 * Clears the collection of selected cells. Then repaints the component.
	 */
	public void clear() {
		this.cells.clear();
		repaint();
	}

	/**
	 * This method is called by the system when a component needs to be painted.
	 * Which can be at one of three times: --when the component first appears --when
	 * the size of the component changes (including resizing by the user) --when
	 * repaint() is called
	 * 
	 * Partially overrides the paintComponent method of JPanel.
	 * 
	 * @param g -- graphics context to draw onto
	 */
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		g.setColor(new Color(201, 201, 201));
		width = getWidth();
		height = getHeight();
		
		// grid rows
		for (int i = 0; i <= rows; i++) {
			g.drawLine(0, rowToPixel(i), getWidth(), rowToPixel(i));
		}
		
		// grid columns
		for (int i = 0; i <= columns; i++) {
			g.drawLine(colToPixel(i), 0, colToPixel(i), getHeight());
		}

		// major row markers
		g.setColor(Color.RED);
		for (int i = 0; i <= rows; i += rowMajorTickSpacing) {
			g.fillRect(0, rowToPixel(i) - 1, getWidth(), 2);
		}

		// major column markers
		g.setColor(Color.BLUE);
		for (int i = 0; i <= columns; i += columnMajorTickSpacing) {
			g.fillRect(colToPixel(i) - 1, 0, 2, getHeight());
		}
		
		// cells
		for (int i = 0; i < cells.size(); i++) {
			g.setColor(cells.get(i).color);
			g.fillRect(colToPixel(cells.get(i).col),
					rowToPixel(cells.get(i).row) - (getHeight() - rowToPixel(cells.get(i).rowSpan)),
					colToPixel(cells.get(i).colSpan), getHeight() - rowToPixel(cells.get(i).rowSpan));
		}

		// preview 
		if (drawing) {
			g.setColor(cellColor);
			g.fillRect(colToPixel(currentColumn), rowToPixel(currentRow) - (getHeight() - rowToPixel(currentHeight)),
					colToPixel(currentWidth), getHeight() - rowToPixel(currentHeight));
		}
	}

	//////////////////////////////////////////////////////////////////////
	// Abstract methods to be implemented in SongEditor and TrackEditor.
	//////////////////////////////////////////////////////////////////////

	/**
	 * This is called when a mouse button is pressed on a given cell. This is NOT
	 * for the MouseListener interface. It will be implemented in your subclasses.
	 * 
	 * @param row     - vertical position index of cell
	 * @param col     - horizontal position index of cell
	 * @param rowSpan - number of rows currently selected (height)
	 * @param colSpan - number of columns currently selected (width)
	 */
	public abstract void onCellPressed(int row, int col, int rowSpan, int colSpan);

	/**
	 * This is called when a mouse is dragged onto a given cell while the buton is
	 * pressed. This is NOT for the MouseMotionListener interface. It will be
	 * implemented in your subclasses.
	 * 
	 * @param row     - vertical position index of cell
	 * @param col     - horizontal position index of cell
	 * @param rowSpan - number of rows currently selected (height)
	 * @param colSpan - number of columns currently selected (width)
	 */
	public abstract void onCellDragged(int row, int col, int rowSpan, int colSpan);

	/**
	 * This is called when a mouse is released on a given cell. This is NOT for the
	 * MouseListener interface. It will be implemented in your subclasses.
	 * 
	 * @param row     - vertical position index of cell
	 * @param col     - horizontal position index of cell
	 * @param rowSpan - number of rows currently selected (height)
	 * @param colSpan - number of columns currently selected (width)
	 */
	public abstract void onCellReleased(int row, int col, int rowSpan, int colSpan);

	/**
	 * This is called when a cell is removed from the collection.
	 * 
	 * @param row - index of cell removed
	 * @param col - index of cell removed
	 */
	public abstract void onCellRemoved(int row, int col);

	//////////////////////////////////////////////////////////////////////
	// The following are methods from the mouse listening interfaces.
	// They are used for drawing cells. Note that they each call one
	// of the abstract methods.
	//////////////////////////////////////////////////////////////////////

	/**
	 * This is called when a mouse button is pressed. Initialize values for a
	 * preview cell and call onCellPressed before repainting.
	 */
	@Override
	public void mousePressed(MouseEvent e) {
		if (e.getButton() == 1) {
			drawing = true;
			currentRow = pixelToRow(e.getY());
			currentColumn = pixelToCol(e.getX());
			currentHeight = Math.max(1, rowRestriction);
			currentWidth = Math.max(1, colRestriction);
			onCellPressed(currentRow, currentColumn, currentHeight, currentWidth);
			repaint();
		}
	}

	/**
	 * This is called when a mouse is moved while a button is pressed. Update values
	 * for the preview cell and call onCellDragged before repainting.
	 */
	@Override
	public void mouseDragged(MouseEvent e) {
		if (drawing) {
			if (rowRestriction > 0) {
				currentRow = pixelToRow(e.getY());
				currentHeight = Math.max(1, rowRestriction);
			} else
				currentHeight = pixelToRow(e.getY()) - currentRow + 1;
			if (colRestriction > 0) {
				currentColumn = pixelToCol(e.getX());
				currentWidth = Math.max(1, colRestriction);
			} else
				currentWidth = pixelToCol(e.getX()) - currentColumn + 1;
			onCellDragged(currentRow, currentColumn, currentHeight, currentWidth);
		}
		repaint();
	}

	/**
	 * This is called when a mouse button is released. If there is a valid preview
	 * cell, add it to the collection and call onCellReleased before repainting.
	 */
	@Override
	public void mouseReleased(MouseEvent e) {
		if (drawing) {
			if (currentHeight > 0 && currentWidth > 0) {
				addCell(currentRow, currentColumn, currentHeight, currentWidth);
			}
			onCellReleased(currentRow, currentColumn, currentHeight, currentWidth);
			currentRow = -1;
			currentColumn = -1;
			currentWidth = -1;
			currentHeight = -1;
			drawing = false;
			repaint();
		}
	}

	/**
	 * This is called when a mouse button is clicked. This is specifically for
	 * removal of a cell when any mouse button other than the left button is
	 * clicked. All cells matching this position are removed and onCellRemoved is
	 * called before repainting.
	 */
	@Override
	public void mouseClicked(MouseEvent e) {
		if (e.getButton() > 1) {
			// remove all cells from the list with this row and column
			int row = pixelToRow(e.getY());
			int col = pixelToCol(e.getX());
			for (int i = 0; i < cells.size(); i++)
				if (cells.get(i).row == row && cells.get(i).col == col) {
					cells.remove(i);
					i--;
				}
			onCellRemoved(row, col);
			repaint();
		}
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	} // currently unused

	@Override
	public void mouseExited(MouseEvent e) {
	} // currently unused

	@Override
	public void mouseMoved(MouseEvent e) {
	} // currently unused

	//////////////////////////////////////////////////////////////////////
	// Private helper methods and Cell class below.
	// You can modify if desired, but you don't need to.
	//////////////////////////////////////////////////////////////////////

	/**
	 * Converts a row index to pixel y value of the top edge of the row.
	 * 
	 * @param row - index
	 * @return pixel y value of the top edge
	 */
	private int rowToPixel(int row) {
		return height - row * height / rows;
	}

	/**
	 * Converts a column index to pixel x value of the left side of the column.
	 * 
	 * @param col - column index
	 * @return pixel x value of the left side
	 */
	private int colToPixel(int col) {
		return col * width / (columns);
	}

	/**
	 * Converts a pixel y value to a row index.
	 * 
	 * @param py - pixel y value
	 * @return index of row containing that pixel
	 */
	private int pixelToRow(int py) {
		return rows * (height - 1 - py) / height;
	}

	/**
	 * Converts a pixel x value to a column index.
	 * 
	 * @param px - pixel x value
	 * @return index of column containing that pixel
	 */
	private int pixelToCol(int px) {
		return columns * px / width;
	}

	/**
	 * Represents a colored cell in the grid.
	 */
	private class Cell {
		public int row;
		public int col;
		public int rowSpan;
		public int colSpan;
		public Color color;

		/**
		 * Constructs a cell object
		 * 
		 * @param row     - vertical position
		 * @param col     - horizontal position
		 * @param rowSpan - height
		 * @param colSpan - width
		 * @param color   - of cell
		 */
		public Cell(int row, int col, int rowSpan, int colSpan, Color color) {
			this.row = row;
			this.col = col;
			this.color = color;
			this.rowSpan = rowSpan;
			this.colSpan = colSpan;
		}
	}

	// Required by a serializable class (ignore for now)
	private static final long serialVersionUID = 1L;
}
