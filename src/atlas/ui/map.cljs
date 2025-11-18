(ns atlas.ui.map
  (:require [replicant.alias :refer [defalias]]))

(defn load-marker [^js map id url]
  (js/Promise.
   (fn [resolve reject]
     (.loadImage map url
      (fn [error image]
        (.addImage map id image #js {:pixelRatio 2})
        (if error
          (reject error)
          (resolve id)))))))

(defn points->feature-collection [points]
  {:type "FeatureCollection"
   :features
   (mapv
    (fn [{:point/keys [label longitude latitude]}]
      {:type "Feature"
       :geometry {:type "Point"
                  :coordinates [longitude latitude]}
       :properties {:id label
                    :label label}})
    points)})

(defn configure-map [^js map {::keys [points]}]
  (-> (load-marker map "blue-marker" "/map-marker.png")
      (.then
       (fn [_]
         (.addSource
          map "points"
          (clj->js
           {:type "geojson"
            :data (points->feature-collection points)}))

         (.addLayer map
          (clj->js
           {:id "points"
            :type "symbol"
            :source "points"
            :layout {:icon-image "blue-marker"
                     :icon-allow-overlap true
                     :text-field '[get label]
                     :text-font ["Open Sans Semibold"]
                     :text-offset [0 0.5]
                     :text-allow-overlap true
                     :text-anchor "top"}}))

         map))))

(defn load-mapbox [^js el api-token]
  (js/Promise.
   (fn [res]
     (if el.ownerDocument.defaultView.mapboxgl
       (res)
       (let [link (.createElement el.ownerDocument "link")
             script (.createElement el.ownerDocument "script")]
         (.addEventListener script "load"
          (fn [_]
            (set! el.ownerDocument.defaultView.mapboxgl.accessToken api-token)
            (res))
          #js {:once true})
         (set! (.-rel link) "stylesheet")
         (set! (.-type link) "text/css")
         (set! (.-href link) "https://api.mapbox.com/mapbox-gl-js/v2.14.1/mapbox-gl.css")
         (set! (.-src script) "https://api.mapbox.com/mapbox-gl-js/v2.14.1/mapbox-gl.js")
         (.appendChild el.ownerDocument.head link)
         (.appendChild el.ownerDocument.head script))))))

(def ^:dynamic *mapbox-api-token* nil)

(defn mount-map [^js node {::keys [center zoom] :as data}]
  (-> (load-mapbox node *mapbox-api-token*)
      (.then
       (fn []
         (let [map (node.ownerDocument.defaultView.mapboxgl.Map.
                    (clj->js
                     {:container node
                      :style "mapbox://styles/mapbox/streets-v12"
                      :center center
                      :zoom zoom}))]
           (js/Promise.
            (fn [res]
              (.on map "load" #(res map)))))))
      (.then #(configure-map % data))))

(defn update-map [^js map {::keys [center zoom points]}]
  (.setZoom map zoom)
  (.panTo map (clj->js center))
  (.setData (.getSource map "points")
              (clj->js (points->feature-collection points))))

(defalias marker-map [attrs children]
  (let [attrs (assoc attrs ::points (mapv second children))]
    [:div.aspect-video
     (-> attrs
         (assoc :replicant/on-mount
                (fn [{:replicant/keys [node remember]}]
                  (-> (mount-map node attrs)
                      (.then #(remember %)))))
         (assoc :replicant/on-update
                #(update-map (:replicant/memory %) attrs)))]))
