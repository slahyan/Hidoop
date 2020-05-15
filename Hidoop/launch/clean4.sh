echo "nettoyage des machines..." 
ssh demusset "pkill java" &
sleep 5
ssh boole "pkill java ; rm -r /tmp/Hidoop" &
sleep 5
ssh kiss "pkill java ; rm -r /tmp/Hidoop" &
sleep 5
ssh queen "pkill java ; rm -r /tmp/Hidoop" &
sleep 5
ssh yoda "pkill java ; rm -r /tmp/Hidoop" &
sleep 5
ssh leia "cd ../../tmp ; rm -r Hidoop"
echo "nettoyage terminé !"

