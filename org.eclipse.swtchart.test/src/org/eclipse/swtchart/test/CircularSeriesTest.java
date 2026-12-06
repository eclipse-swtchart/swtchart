/*******************************************************************************
 * Copyright (c) 2026 Aleksandar Kurtakov and others.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Aleksandar Kurtakov - initial API and implementation
 *******************************************************************************/
package org.eclipse.swtchart.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swtchart.IAxis;
import org.eclipse.swtchart.ICircularSeries;
import org.eclipse.swtchart.ISeries.SeriesType;
import org.eclipse.swtchart.test.util.ChartTestCase;
import org.junit.jupiter.api.Test;

/**
 * Test case for pie and doughnut series.
 */
public class CircularSeriesTest extends ChartTestCase {

	/**
	 * A pie whose values are all 0 is drawn as an empty circle, without slice boundaries.
	 */
	@Test
	public void testAllZeroPie() {

		checkAllZero(SeriesType.PIE, 1);
	}

	/**
	 * A doughnut whose values are all 0 is drawn as an empty ring, without slice boundaries.
	 */
	@Test
	public void testAllZeroDoughnut() {

		checkAllZero(SeriesType.DOUGHNUT, 2);
	}

	/**
	 * @param type
	 *            the circular series type
	 * @param level
	 *            the level of the slices, in axis units from the center
	 */
	private void checkAllZero(SeriesType type, int level) {

		ICircularSeries<?> series = (ICircularSeries<?>)chart.getSeriesSet().createSeries(type, "series");
		series.setSeries(new String[]{"a", "b", "c"}, new double[]{0, 0, 0});
		showChart();
		IAxis xAxis = chart.getAxisSet().getXAxis(0);
		IAxis yAxis = chart.getAxisSet().getYAxis(0);
		int xZero = xAxis.getPixelCoordinate(0);
		int yZero = yAxis.getPixelCoordinate(0);
		int unit = xAxis.getPixelCoordinate(1) - xZero;
		Image image = chart.getPlotArea().getImage();
		try {
			ImageData data = image.getImageData();
			RGB background = chart.getPlotArea().getBackground().getRGB();
			// Every slice starts at 0 degrees, so a boundary line would cross the ring there.
			int inside = xZero + (int)((level - 0.5) * unit);
			assertEquals(background, data.palette.getRGB(data.getPixel(inside, yZero)), "slice boundary drawn inside the empty ring");
			// The outline of the ring is still drawn, check on the other side.
			boolean outline = false;
			int edge = xZero - level * unit;
			for(int x = edge - 2; x <= edge + 2; x++) {
				outline |= !background.equals(data.palette.getRGB(data.getPixel(x, yZero)));
			}
			assertTrue(outline, "outline of the empty ring not drawn");
		} finally {
			image.dispose();
		}
	}
}
