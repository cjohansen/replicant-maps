(ns atlas.dev
  (:require [atlas.core :as app]
            [atlas.data :as data]
            [atlas.progressive-enhancement :as pe]
            [atlas.ui.map :as map]))

(defonce store
  (atom {:cities data/cities}))

(set! map/*mapbox-api-token* "pk.eyJ1IjoiY3JvbWxlY2giLCJhIjoiY204anV4bWZrMDRvdDJrcXUyaHlkbngxMiJ9.SrU5cZeH8-cL-awOqbnDjw")

(defonce el (js/document.getElementById "app"))

(defn ^:dev/after-load main []
  ;; Add additional dev-time tooling here
  (when el
    (app/main store el))
  (pe/main))
