(ns atlas.ui.map
  (:require [replicant.alias :refer [defalias]]))

(defalias marker-map [attrs children]
  [:div.aspect-video (assoc attrs :data-client-feature "marker-map")
   [:script
    {:type "application/edn"
     :innerHTML
     (pr-str
      (->> (keys attrs)
           (filter (comp #{"atlas.ui.map"} namespace))
           (select-keys attrs)
           (into {::points (mapv second children)})))}]])
