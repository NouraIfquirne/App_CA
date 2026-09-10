import DetailPdvPage from "../components/DetailPdvPage";
import { exerciceCourant } from "../utils/detailPdvExercice";

function DetailPdvA() {
  return <DetailPdvPage config={exerciceCourant()} />;
}

export default DetailPdvA;
