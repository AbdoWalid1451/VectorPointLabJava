package controllers;

import java.util.List;

import models.CoordinateSystem;

/** Raw (text) input of one point: its coordinate system and the three entries. */
public record PointInput(CoordinateSystem system, List<String> values) {
}
