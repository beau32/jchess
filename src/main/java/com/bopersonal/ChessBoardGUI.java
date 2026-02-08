package com.bopersonal;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

public class ChessBoardGUI extends JPanel {
    private static final int CELL_SIZE = 80;
    private static final int MARGIN = 25; // Space for row/column labels
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color SELECTED_COLOR = new Color(130, 151, 105, 180);
    
    private Board board;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private MoveListener moveListener;
    
    // Unicode chess piece symbols
    private static final String WHITE_KING = "\u2654";
    private static final String WHITE_QUEEN = "\u2655";
    private static final String WHITE_ROOK = "\u2656";
    private static final String WHITE_BISHOP = "\u2657";
    private static final String WHITE_KNIGHT = "\u2658";
    private static final String WHITE_PAWN = "\u2659";
    private static final String BLACK_KING = "\u265A";
    private static final String BLACK_QUEEN = "\u265B";
    private static final String BLACK_ROOK = "\u265C";
    private static final String BLACK_BISHOP = "\u265D";
    private static final String BLACK_KNIGHT = "\u265E";
    private static final String BLACK_PAWN = "\u265F";
    
    public interface MoveListener {
        void onMoveAttempted(int fromRow, int fromCol, int toRow, int toCol);
    }
    
    public ChessBoardGUI(Board board) {
        this.board = board;
        setPreferredSize(new Dimension(CELL_SIZE * 8 + MARGIN * 2, CELL_SIZE * 8 + MARGIN * 2));
        setBackground(Color.WHITE);
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }
    
    public void setMoveListener(MoveListener listener) {
        this.moveListener = listener;
    }
    
    private void handleClick(int x, int y) {
        // Adjust for margins
        int boardX = x - MARGIN;
        int boardY = y - MARGIN;
        
        // Check if click is within the board area (entire 8x8 grid)
        if (boardX < 0 || boardX >= CELL_SIZE * 8 || 
            boardY < 0 || boardY >= CELL_SIZE * 8) {
            return;
        }
        
        // Calculate which square was clicked (dividing by CELL_SIZE maps entire square to one index)
        int col = boardX / CELL_SIZE;
        int row = 7 - (boardY / CELL_SIZE); // Flip Y coordinate to match board notation
        
        if (selectedRow == -1) {
            // First click - select a piece from anywhere in the square
            Piece piece = board.getPiece(row, col);
            if (piece != null) {
                selectedRow = row;
                selectedCol = col;
                repaint();
            }
        } else {
            // Second click - attempt move to destination square (clicking anywhere in square registers move)
            if (moveListener != null) {
                moveListener.onMoveAttempted(selectedRow, selectedCol, row, col);
            }
            
            // Clear selection after move attempt
            selectedRow = -1;
            selectedCol = -1;
            repaint();
        }
    }
    
    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw board squares
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int x = MARGIN + col * CELL_SIZE;
                int y = MARGIN + (7 - row) * CELL_SIZE; // Flip Y coordinate
                
                // Determine square color
                boolean isLight = (row + col) % 2 != 0;
                g2d.setColor(isLight ? LIGHT_SQUARE : DARK_SQUARE);
                g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                
                // Highlight selected square
                if (row == selectedRow && col == selectedCol) {
                    g2d.setColor(SELECTED_COLOR);
                    g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                }
                
                // Draw piece
                Piece piece = board.getPiece(row, col);
                if (piece != null) {
                    String symbol = getPieceSymbol(piece);
                    g2d.setFont(new Font("Serif", Font.PLAIN, 60));
                    
                    // White pieces: white text, Black pieces: black text
                    if (piece.getColor().equals("White")) {
                        g2d.setColor(Color.WHITE);
                    } else {
                        g2d.setColor(Color.BLACK);
                    }
                    
                    FontMetrics fm = g2d.getFontMetrics();
                    int textWidth = fm.stringWidth(symbol);
                    int textHeight = fm.getAscent();
                    int textX = x + (CELL_SIZE - textWidth) / 2;
                    int textY = y + (CELL_SIZE + textHeight) / 2 - 5;
                    
                    g2d.drawString(symbol, textX, textY);
                }
            }
        }
        
        // Draw board coordinates
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.setColor(new Color(60, 60, 60));
        for (int i = 0; i < 8; i++) {
            // Column letters (a-h) at bottom
            String colLabel = String.valueOf((char) ('a' + i));
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(colLabel);
            g2d.drawString(colLabel, MARGIN + i * CELL_SIZE + CELL_SIZE / 2 - textWidth / 2, 
                          MARGIN + CELL_SIZE * 8 + 18);
            
            // Row numbers (1-8) on left side
            String rowLabel = String.valueOf(i + 1);
            textWidth = fm.stringWidth(rowLabel);
            g2d.drawString(rowLabel, MARGIN - textWidth - 8, 
                          MARGIN + (7 - i) * CELL_SIZE + CELL_SIZE / 2 + 5);
        }
    }
    
    private String getPieceSymbol(Piece piece) {
        String type = piece.getType().toLowerCase();
        boolean isWhite = piece.getColor().equals("White");
        
        switch (type) {
            case "king": return isWhite ? WHITE_KING : BLACK_KING;
            case "queen": return isWhite ? WHITE_QUEEN : BLACK_QUEEN;
            case "rook": return isWhite ? WHITE_ROOK : BLACK_ROOK;
            case "bishop": return isWhite ? WHITE_BISHOP : BLACK_BISHOP;
            case "knight": return isWhite ? WHITE_KNIGHT : BLACK_KNIGHT;
            case "pawn": return isWhite ? WHITE_PAWN : BLACK_PAWN;
            default: return "?";
        }
    }
}
