import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RagvehiclestatuslistComponent } from './ragvehiclestatuslist.component';

describe('RagvehiclestatuslistComponent', () => {
  let component: RagvehiclestatuslistComponent;
  let fixture: ComponentFixture<RagvehiclestatuslistComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RagvehiclestatuslistComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RagvehiclestatuslistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
