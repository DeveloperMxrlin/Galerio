"use client";

import Masonry from "react-masonry-css";
import ImageItem from "./ImageItem";

const breakpointColumnsObj = {
  default: 5,
  1600: 4,
  1200: 3,
  800: 2,
  500: 1,
};

export default function MasonryGallery({ images, onImageClick }) {
  return (
    <Masonry
      breakpointCols={breakpointColumnsObj}
      className="flex gap-4"
      columnClassName="masonry-column flex flex-col gap-4"
    >
      {images.map(img => (
        <ImageItem key={img.id} id={img.id} fileType={img.fileType} onClick={onImageClick} />
      ))}
    </Masonry>
  );
}
