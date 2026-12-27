/*
 * This file is part of adventurex, licensed under the MIT License.
 *
 * Copyright (c) 2017-2026 PaperMC
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package io.papermc.adventurex.nbt.dfu;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.kyori.adventure.nbt.ArrayBinaryTag;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.BinaryTagType;
import net.kyori.adventure.nbt.BinaryTagTypes;
import net.kyori.adventure.nbt.ByteArrayBinaryTag;
import net.kyori.adventure.nbt.ByteBinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.DoubleBinaryTag;
import net.kyori.adventure.nbt.EndBinaryTag;
import net.kyori.adventure.nbt.FloatBinaryTag;
import net.kyori.adventure.nbt.IntArrayBinaryTag;
import net.kyori.adventure.nbt.IntBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.nbt.LongArrayBinaryTag;
import net.kyori.adventure.nbt.LongBinaryTag;
import net.kyori.adventure.nbt.NumberBinaryTag;
import net.kyori.adventure.nbt.ShortBinaryTag;
import net.kyori.adventure.nbt.StringBinaryTag;

final class BinaryTagOpsImpl implements BinaryTagOps {
  static final BinaryTagOpsImpl INSTANCE = new BinaryTagOpsImpl();

  static String unwrapString(final BinaryTag tag) {
    if (tag instanceof final StringBinaryTag stringBinaryTag) {
      return stringBinaryTag.value();
    } else {
      throw new IllegalArgumentException("Expected a string, got " + tag.type());
    }
  }

  static DataResult<String> unwrapStringResult(final BinaryTag tag) {
    if (tag instanceof final StringBinaryTag stringBinaryTag) {
      return DataResult.success(stringBinaryTag.value());
    } else {
      return DataResult.error(() -> "Expected a string, got " + tag.type());
    }
  }

  static ListBinaryTag list(final List<? extends BinaryTag> values) {
    if (values.isEmpty()) {
      return ListBinaryTag.empty();
    }
    final BinaryTagType<? extends BinaryTag> type = values.getFirst().type();
    for (final BinaryTag value : values) {
      if (value.type() != type) {
        return ListBinaryTag.heterogeneousListBinaryTag(values.size()).add(values).build();
      }
    }
    return ListBinaryTag.listBinaryTag(type, List.copyOf(values));
  }

  @Override
  public BinaryTag empty() {
    return CompoundBinaryTag.empty();
  }

  @Override
  public <U> U convertTo(final DynamicOps<U> outOps, final BinaryTag input) {
    return switch (input) {
      case CompoundBinaryTag compoundBinaryTag -> this.convertMap(outOps, compoundBinaryTag);
      case ListBinaryTag listBinaryTag -> this.convertList(outOps, listBinaryTag);
      case ByteArrayBinaryTag byteArrayBinaryTag -> outOps.createByteList(ByteBuffer.wrap(byteArrayBinaryTag.value()));
      case IntArrayBinaryTag intArrayBinaryTag -> outOps.createIntList(intArrayBinaryTag.stream());
      case LongArrayBinaryTag longArrayBinaryTag -> outOps.createLongList(longArrayBinaryTag.stream());
      case StringBinaryTag stringBinaryTag -> outOps.createString(stringBinaryTag.value());
      case ByteBinaryTag byteBinaryTag -> outOps.createByte(byteBinaryTag.byteValue());
      case ShortBinaryTag shortBinaryTag -> outOps.createShort(shortBinaryTag.shortValue());
      case IntBinaryTag intBinaryTag -> outOps.createInt(intBinaryTag.intValue());
      case LongBinaryTag longBinaryTag -> outOps.createLong(longBinaryTag.longValue());
      case FloatBinaryTag floatBinaryTag -> outOps.createFloat(floatBinaryTag.floatValue());
      case DoubleBinaryTag doubleBinaryTag -> outOps.createDouble(doubleBinaryTag.doubleValue());
      case EndBinaryTag ignored -> outOps.empty();
    };
  }

  @Override
  public DataResult<Number> getNumberValue(final BinaryTag input) {
    if (input instanceof final NumberBinaryTag numberBinaryTag) {
      return DataResult.success(numberBinaryTag.numberValue());
    } else {
      return DataResult.error(() -> "Expected a number, got " + input.type());
    }
  }

  @Override
  public BinaryTag createNumeric(final Number i) {
    return switch (i) {
      case final Byte b -> ByteBinaryTag.byteBinaryTag(b);
      case final Short s -> ShortBinaryTag.shortBinaryTag(s);
      case final Integer j -> IntBinaryTag.intBinaryTag(j);
      case final Long l -> LongBinaryTag.longBinaryTag(l);
      case final Float f -> FloatBinaryTag.floatBinaryTag(f);
      case final Double d -> DoubleBinaryTag.doubleBinaryTag(d);
      default -> DoubleBinaryTag.doubleBinaryTag(i.doubleValue());
    };
  }

  @Override
  public DataResult<Boolean> getBooleanValue(final BinaryTag input) {
    if (input instanceof final NumberBinaryTag numberBinaryTag) {
      return DataResult.success(numberBinaryTag.doubleValue() != 0);
    } else {
      return DataResult.error(() -> "Expected a boolean, got " + input.type());
    }
  }

  @Override
  public BinaryTag createBoolean(final boolean value) {
    return ByteBinaryTag.byteBinaryTag((byte) (value ? 1 : 0));
  }

  @Override
  public DataResult<String> getStringValue(final BinaryTag input) {
    if (input instanceof final StringBinaryTag stringBinaryTag) {
      return DataResult.success(stringBinaryTag.value());
    } else {
      return DataResult.error(() -> "Expected a string, got " + input.type());
    }
  }

  @Override
  public BinaryTag createString(final String value) {
    return StringBinaryTag.stringBinaryTag(value);
  }

  @Override
  public DataResult<BinaryTag> mergeToList(final BinaryTag list, final BinaryTag value) {
    return this.mergeToList(list, List.of(value));
  }

  @Override
  public DataResult<BinaryTag> mergeToList(final BinaryTag list, final List<BinaryTag> values) {
    if (list.equals(this.empty())) {
      return DataResult.success(list(values));
    }
    return this.getStream(list).map(elements -> {
      final ListBinaryTag merged = list(Stream.concat(elements, values.stream()).toList());
      if (!(list instanceof ArrayBinaryTag) || merged.size() == values.size()) {
        return merged;
      } else if (merged.elementType() == BinaryTagTypes.BYTE) {
        return this.createByteList(this.getByteBuffer(merged).getOrThrow());
      } else if (merged.elementType() == BinaryTagTypes.INT) {
        return this.createIntList(this.getIntStream(merged).getOrThrow());
      } else if (merged.elementType() == BinaryTagTypes.LONG) {
        return this.createLongList(this.getLongStream(merged).getOrThrow());
      } else {
        return merged;
      }
    }).setPartial(list);
  }

  @Override
  public DataResult<BinaryTag> mergeToMap(final BinaryTag map, final BinaryTag key, final BinaryTag value) {
    if (map.equals(this.empty())) {
      return unwrapStringResult(key).<BinaryTag>map(keyString -> CompoundBinaryTag.from(Map.of(keyString, value))).setPartial(map);
    } else if (!(map instanceof final CompoundBinaryTag compoundBinaryTag)) {
      return DataResult.error(() -> "Expected a compound, got " + map.type(), map);
    } else {
      return unwrapStringResult(key).<BinaryTag>map(keyString -> compoundBinaryTag.put(keyString, value)).setPartial(map);
    }
  }

  @Override
  public DataResult<BinaryTag> mergeToMap(final BinaryTag map, final MapLike<BinaryTag> values) {
    if (!(map instanceof final CompoundBinaryTag compoundBinaryTag)) {
      return DataResult.error(() -> "Expected a compound, got " + map.type(), map);
    }
    final CompoundBinaryTag.Builder builder = CompoundBinaryTag.builder().put(compoundBinaryTag);
    final List<BinaryTag> missed = new ArrayList<>();
    values.entries().forEach(entry -> {
      if (entry.getFirst() instanceof final StringBinaryTag key) {
        builder.put(key.value(), entry.getSecond());
      } else {
        missed.add(entry.getFirst());
      }
    });
    final CompoundBinaryTag merged = builder.build();
    return missed.isEmpty() ? DataResult.success(merged) : DataResult.error(() -> "Expected string keys, got " + missed, merged);
  }

  @Override
  public DataResult<MapLike<BinaryTag>> getMap(final BinaryTag input) {
    if (input instanceof final CompoundBinaryTag compoundBinaryTag) {
      return DataResult.success(new CompoundMapLike(compoundBinaryTag));
    } else {
      return DataResult.error(() -> "Expected a compound, got " + input.type());
    }
  }

  @Override
  public DataResult<Stream<Pair<BinaryTag, BinaryTag>>> getMapValues(final BinaryTag input) {
    if (input instanceof final CompoundBinaryTag compoundBinaryTag) {
      return DataResult.success(compoundBinaryTag.stream()
          .map(entry -> Pair.of(StringBinaryTag.stringBinaryTag(entry.getKey()), entry.getValue())));
    } else {
      return DataResult.error(() -> "Expected a compound, got " + input.type());
    }
  }

  @Override
  public BinaryTag createMap(final Stream<Pair<BinaryTag, BinaryTag>> map) {
    final CompoundBinaryTag.Builder builder = CompoundBinaryTag.builder();
    map.forEach(entry -> builder.put(unwrapString(entry.getFirst()), entry.getSecond()));
    return builder.build();
  }

  @Override
  public DataResult<Stream<BinaryTag>> getStream(final BinaryTag input) {
    return switch (input) {
      case final ListBinaryTag listBinaryTag -> DataResult.success(listBinaryTag.unwrapHeterogeneity().stream());
      case final ByteArrayBinaryTag byteArrayBinaryTag -> {
        final byte[] bytes = byteArrayBinaryTag.value();
        yield DataResult.success(IntStream.range(0, bytes.length).mapToObj(i -> ByteBinaryTag.byteBinaryTag(bytes[i])));
      }
      case final IntArrayBinaryTag intArrayBinaryTag -> DataResult.success(intArrayBinaryTag.stream().mapToObj(IntBinaryTag::intBinaryTag));
      case final LongArrayBinaryTag longArrayBinaryTag -> DataResult.success(longArrayBinaryTag.stream().mapToObj(LongBinaryTag::longBinaryTag));
      default -> DataResult.error(() -> "Expected a list, got " + input.type());
    };
  }

  @Override
  public BinaryTag createList(final Stream<BinaryTag> input) {
    return list(input.toList());
  }

  @Override
  public DataResult<ByteBuffer> getByteBuffer(final BinaryTag input) {
    if (input instanceof final ByteArrayBinaryTag byteArrayBinaryTag) {
      return DataResult.success(ByteBuffer.wrap(byteArrayBinaryTag.value()));
    } else {
      return BinaryTagOps.super.getByteBuffer(input);
    }
  }

  @Override
  public BinaryTag createByteList(final ByteBuffer input) {
    final byte[] bytes = new byte[input.capacity()];
    input.duplicate().clear().get(0, bytes);
    return ByteArrayBinaryTag.byteArrayBinaryTag(bytes);
  }

  @Override
  public DataResult<IntStream> getIntStream(final BinaryTag input) {
    if (input instanceof final IntArrayBinaryTag intArrayBinaryTag) {
      return DataResult.success(intArrayBinaryTag.stream());
    } else {
      return BinaryTagOps.super.getIntStream(input);
    }
  }

  @Override
  public BinaryTag createIntList(final IntStream input) {
    return IntArrayBinaryTag.intArrayBinaryTag(input.toArray());
  }

  @Override
  public DataResult<LongStream> getLongStream(final BinaryTag input) {
    if (input instanceof final LongArrayBinaryTag longArrayBinaryTag) {
      return DataResult.success(longArrayBinaryTag.stream());
    } else {
      return BinaryTagOps.super.getLongStream(input);
    }
  }

  @Override
  public BinaryTag createLongList(final LongStream input) {
    return LongArrayBinaryTag.longArrayBinaryTag(input.toArray());
  }

  @Override
  public DataResult<BinaryTag> get(final BinaryTag input, final String key) {
    if (input instanceof final CompoundBinaryTag compoundBinaryTag) {
      final BinaryTag tag = compoundBinaryTag.get(key);
      if (tag != null) {
        return DataResult.success(tag);
      } else {
        return DataResult.error(() -> "Missing key '" + key + "' in map");
      }
    } else {
      return DataResult.error(() -> "Expected a compound tag, got " + input.type());
    }
  }

  @Override
  public DataResult<BinaryTag> getGeneric(final BinaryTag input, final BinaryTag key) {
    return unwrapStringResult(key).flatMap(stringKey -> this.get(input, stringKey));
  }

  @Override
  public BinaryTag set(final BinaryTag input, final String key, final BinaryTag value) {
    if (this.empty().equals(input)) {
      return CompoundBinaryTag.from(Map.of(key, value));
    } else if (input instanceof CompoundBinaryTag compoundBinaryTag) {
      return compoundBinaryTag.put(key, value);
    } else {
      return input;
    }
  }

  @Override
  public BinaryTag update(final BinaryTag input, final String key, final Function<BinaryTag, BinaryTag> function) {
    if (this.empty().equals(input)) {
      return input;
    } else if (input instanceof final CompoundBinaryTag compoundBinaryTag) {
      final BinaryTag old = compoundBinaryTag.get(key);
      if (old != null) {
        return compoundBinaryTag.put(key, function.apply(old));
      }
    }
    return input;
  }

  @Override
  public RecordBuilder<BinaryTag> mapBuilder() {
    return new CompoundBinaryTagRecordBuilder(this);
  }

  @Override
  public BinaryTag remove(final BinaryTag input, final String key) {
    if (input instanceof final CompoundBinaryTag compoundBinaryTag) {
      return compoundBinaryTag.remove(key);
    } else {
      return input;
    }
  }

  @Override
  public BinaryTag emptyMap() {
    return CompoundBinaryTag.empty();
  }

  @Override
  public BinaryTag emptyList() {
    return ListBinaryTag.empty();
  }

  @Override
  public BinaryTag createByte(final byte value) {
    return ByteBinaryTag.byteBinaryTag(value);
  }

  @Override
  public BinaryTag createShort(final short value) {
    return ShortBinaryTag.shortBinaryTag(value);
  }

  @Override
  public BinaryTag createInt(final int value) {
    return IntBinaryTag.intBinaryTag(value);
  }

  @Override
  public BinaryTag createLong(final long value) {
    return LongBinaryTag.longBinaryTag(value);
  }

  @Override
  public BinaryTag createFloat(final float value) {
    return FloatBinaryTag.floatBinaryTag(value);
  }

  @Override
  public BinaryTag createDouble(final double value) {
    return DoubleBinaryTag.doubleBinaryTag(value);
  }
}
