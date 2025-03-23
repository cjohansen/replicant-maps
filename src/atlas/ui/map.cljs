(ns atlas.ui.map)

(defn mount-map [^js node {:keys [center zoom]}]
  (js/mapboxgl.Map.
   (clj->js
    {:container node
     :style "mapbox://styles/mapbox/streets-v12"
     :center center
     :zoom zoom})))

(defn update-map [^js map {:keys [center zoom]}]
  (.setZoom map zoom)
  (.panTo map (clj->js center)))

(defn render-map [data]
  [:div.aspect-video.mb-4
   {:replicant/on-mount
    (fn [{:replicant/keys [node remember]}]
      (remember (mount-map node data)))

    :replicant/on-update
    #(update-map (:replicant/memory %) data)}])
