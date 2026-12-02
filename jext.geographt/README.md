# geographt
The library `geographt` extends `jgrapht` to support vertices and edges containing, natively,
`geotools` primitives and 2D coordinates:



```
Geometry (org.locationtech.jts.geom)
    GeometryCollection (org.locationtech.jts.geom)
        MultiLineString (org.locationtech.jts.geom)     Lineal
            MultiCurve (org.geotools.geometry.jts)      Lineal
        MultiPoint (org.locationtech.jts.geom)          Puntal
        MultiPolygon (org.locationtech.jts.geom)        Polygonal
            MultiSurface (org.geotools.geometry.jts)    Polygonal
    LineString (org.locationtech.jts.geom)              Lineal
        CompoundCurve (org.geotools.geometry.jts)       Lineal
        CircularString (org.geotools.geometry.jts)      Lineal
        LinearRing (org.locationtech.jts.geom)          Lineal
            CircularRing (org.geotools.geometry.jts)    Lineal, CurvedRing
            CompoundRing (org.geotools.geometry.jts)    Lineal, CurvedRing
    Polygon (org.locationtech.jts.geom)                 Polygonal
        CurvePolygon (org.geotools.geometry.jts)        Polygonal
    Point (org.locationtech.jts.geom)                   Puntal
```
```

DataStore (org.geotools.api.data)
    FileDataStore (org.geotools.api.data)
        GeoJSONDataStore (org.geotools.data.geojson.store)
        ShapefileDataStore (org.geotools.data.shapefile)
    ContentDataStore (org.geotools.data.store)
        GeoJSONDataStore (org.geotools.data.geojson.store)
        ShapefileDataStore (org.geotools.data.shapefile)
        MemoryDataStore (org.geotools.data.memory)
    DecoratingDataStore (org.geotools.data.store)
    DirectoryDataStore (org.geotools.data.directory)
```

```

PropertyType (org.geotools.api.feature.type)
    OperationType (org.geotools.api.feature.type)
    PropertyTypeImpl (org.geotools.feature.type)
        AttributeTypeImpl (org.geotools.feature.type)
            ComplexTypeImpl (org.geotools.feature.type)
                FeatureTypeImpl (org.geotools.feature.type)
                    SimpleFeatureTypeImpl (org.geotools.feature.simple)
            GeometryTypeImpl (org.geotools.feature.type)
        AssociationTypeImpl (org.geotools.feature.type)
    AssociationType (org.geotools.api.feature.type)
        AssociationTypeImpl (org.geotools.feature.type)
    AttributeType (org.geotools.api.feature.type)
        ComplexType (org.geotools.api.feature.type)
            AbstractLazyComplexTypeImpl (org.geotools.feature.type)
        ComplexTypeImpl (org.geotools.feature.type)
            FeatureTypeImpl (org.geotools.feature.type)
                SimpleFeatureTypeImpl (org.geotools.feature.simple)
        FeatureType (org.geotools.api.feature.type)
            SimpleFeatureType (org.geotools.api.feature.simple)
                SimpleFeatureTypeImpl (org.geotools.feature.simple)
            FeatureTypeImpl (org.geotools.feature.type)
                SimpleFeatureTypeImpl (org.geotools.feature.simple)
    AttributeTypeImpl (org.geotools.feature.type)
        ComplexTypeImpl (org.geotools.feature.type)
            FeatureTypeImpl (org.geotools.feature.type)
                SimpleFeatureTypeImpl (org.geotools.feature.simple)
        GeometryTypeImpl (org.geotools.feature.type)
    AbstractLazyAttributeTypeImpl (org.geotools.feature.type)
        AbstractLazyComplexTypeImpl (org.geotools.feature.type)
    GeometryType (org.geotools.api.feature.type)
        GeometryTypeImpl (org.geotools.feature.type)
```
