package com.example.whackamole;

import android.widget.ImageView;

/**
 * Represents one hole of the 3x3 grid.
 *
 * <p>A {@code Mole} owns the {@link ImageView} that draws the hole, and knows whether the mole is
 * currently showing in that hole. Hiding and showing the mole only swaps the drawable, so no extra
 * view hierarchy is needed.</p>
 */
public class Mole {

    /** Position of this hole in the grid, 0 (top-left) to 8 (bottom-right). */
    private int index;

    /** The view that displays this hole. */
    private ImageView imageView;

    /** True while the mole is visible in this hole and can be tapped for a point. */
    private boolean isVisible;

    /**
     * Creates a mole for the given hole.
     *
     * @param index     position of the hole in the grid
     * @param imageView the view that displays the hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
        // Every hole starts empty.
        this.imageView.setImageResource(R.drawable.img_without_mole);
    }

    /**
     * @return the position of this hole in the grid
     */
    public int getIndex() {
        return index;
    }

    /**
     * @return the view that displays this hole
     */
    public ImageView getImageView() {
        return imageView;
    }

    /**
     * @return true while the mole is showing and tappable
     */
    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Shows or hides the mole by swapping the drawable of the hole.
     *
     * @param visible true to show the mole, false to show the empty hole
     */
    public void setVisible(boolean visible) {
        this.isVisible = visible;
        imageView.setImageResource(visible ? R.drawable.img_with_mole : R.drawable.img_without_mole);
    }
}
