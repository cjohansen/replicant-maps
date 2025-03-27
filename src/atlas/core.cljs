(ns atlas.core
  (:require [atlas.ui :as ui]
            [clojure.walk :as walk]
            [replicant.dom :as r]))

(defn interpolate [event data]
  (walk/postwalk
   (fn [x]
     (case x
       :event/target.value (.. event -target -value)
       ;; Add more cases as needed
       x))
   data))

(defn execute-actions [store e actions]
  (doseq [[action & args] actions]
    (case action
      :store/assoc-in (apply swap! store assoc-in args)
      :event/prevent-default (.preventDefault e)
      (println "Unknown action" action "with arguments" args))))

(defn main [store el]
  (add-watch
   store ::render
   (fn [_ _ _ state]
     (r/render el (ui/render-page state))))

  (r/set-dispatch!
   (fn [{:keys [replicant/dom-event]} actions]
     (->> actions
          (interpolate dom-event)
          (execute-actions store dom-event))))

  ;; Trigger the initial render
  (swap! store assoc :app/started-at (js/Date.)))
