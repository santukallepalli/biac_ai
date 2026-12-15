import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersExteriorComponent } from './masters-exterior.component';

describe('MastersExteriorComponent', () => {
  let component: MastersExteriorComponent;
  let fixture: ComponentFixture<MastersExteriorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersExteriorComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersExteriorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
