echo "nettoyage des machines..." 
ssh demusset "pkill java " &
sleep 5
ssh boole "pkill java " &
sleep 5
ssh yoda "pkill java" &
sleep 5
ssh leia "cd ../../tmp ; rm -r Hidoop"
echo "nettoyage terminé !"

