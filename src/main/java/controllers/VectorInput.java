package controllers;

import java.util.List;

import models.CoordinateSystem;

/**
 * Raw (text) input of one vector: its coordinate system, its three components and the point where
 * the vector is located. Cylindrical / spherical components are taken along the local unit vectors
 * at that location.
 */
public record VectorInput(CoordinateSystem system, List<String> values, PointInput location) {
}
