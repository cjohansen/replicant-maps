(ns atlas.ui.map)

(defn load-mapbox [^js el api-token]
  (js/Promise.
   (fn [res]
     (if js/window.mapboxgl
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

(defn mount-map [^js node {:keys [center zoom]}]
  (-> (load-mapbox node *mapbox-api-token*)
      (.then
       #(js/mapboxgl.Map.
         (clj->js
          {:container node
           :style "mapbox://styles/mapbox/streets-v12"
           :center center
           :zoom zoom})))))

(defn update-map [^js map {:keys [center zoom]}]
  (.setZoom map zoom)
  (.panTo map (clj->js center)))

(defn render-map [data]
  [:div.aspect-video.mb-4
   {:replicant/on-mount
    (fn [{:replicant/keys [node remember]}]
      (-> (mount-map node data)
          (.then #(remember %))))

    :replicant/on-update
    #(update-map (:replicant/memory %) data)}])
